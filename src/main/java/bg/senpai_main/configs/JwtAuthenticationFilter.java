package bg.senpai_main.configs;

import bg.senpai_main.enums.Role;
import bg.senpai_main.services.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try{
            if(jwtService.validateJwtToken(token)){
                UUID userId = UUID.fromString(jwtService.getUserId(token));
                String username = jwtService.getUsername(token);
                List<Role> roles = jwtService.getRoles(token);

                MemberData memberData = MemberData.builder()
                        .userId(userId)
                        .roles(roles.stream().map(r -> new SimpleGrantedAuthority(r.name())).toList())
                        .username(username).
                        build();

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                memberData,
                                null,
                                roles.stream().map(r -> new SimpleGrantedAuthority(r.name())).toList()
                        );

                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);

                filterChain.doFilter(request, response);
            }
        }catch(Exception e){
            String content = String.format(
                    """
                    {
                        "status": 401,
                        "message": "Invalid or expired token: %s",
                        "timestamp": %d
                    }
                    """,
                    e.getMessage().replace("\"", "\\\""),
                    System.currentTimeMillis()
            );

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(content);
            return;
        }

    }
}