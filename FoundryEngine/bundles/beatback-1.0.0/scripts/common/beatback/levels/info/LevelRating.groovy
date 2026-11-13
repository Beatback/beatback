package common.beatback.levels.info

record LevelRating(LevelDifficulty difficulty, Boolean featured) {
    static final LevelRating DEFAULT = new LevelRating(LevelDifficulty.DASH, false)

    String format() {
        return "${difficulty().symbol}${featured() ? "*" : ""}"
    }

    enum LevelDifficulty {
        DASH("-", "cdcdcd"),
        TILDE("~", "00f2ff"),
        COMMA(",", "00ff1b"),
        PERIOD(".", "00ff1b"),
        ELLIPSIS("...", "fff200"),
        SLASH("/", "ffbc00"),
        HASH("#", "ff8600"),
        BANG("!", "ff3600"),
        INTERROBANG("?!", "ff0086"),
        TRIPLE_BANG("!!!", "d700ff")

        public String symbol
        public String hexColor

        private LevelDifficulty(String symbol, String hexColor) {
            this.symbol = symbol
            this.hexColor = hexColor
        }
    }
}