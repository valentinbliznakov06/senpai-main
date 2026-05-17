package bg.senpai_main.configs;

public enum RedisValue {
    COMMENTS_BY_EPISODE(Values.COMMENTS_BY_EPISODE),
    FAVORITES_BY_MEMBER(Values.FAVORITES_BY_MEMBER),
    WATCH_HISTORY_BY_MEMBER(Values.WATCH_HISTORY_BY_MEMBER) ,
    MEMBER_BY_ID(Values.MEMBER_BY_ID);

    private final String value;

    RedisValue(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    public static class Values {
        public static final String COMMENTS_BY_EPISODE = "comments_by_episode";
        public static final String FAVORITES_BY_MEMBER = "favorites_by_member";
        public static final String WATCH_HISTORY_BY_MEMBER = "watch_history_by_member";
        public static final String MEMBER_BY_ID = "member_by_id";
    }
}
