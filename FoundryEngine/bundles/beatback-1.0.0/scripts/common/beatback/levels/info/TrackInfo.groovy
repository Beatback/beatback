package common.beatback.levels.info

record TrackInfo(String author, String name, String ext) {
    final static private String SEP = " - "
    final static def DEFAULT = new TrackInfo("???", "???", "")

    String format() {
        return "${author()}${SEP}${name()}"
    }
    static TrackInfo fromFormat(String format) {
        def info = format.split(SEP, 2)
        return new TrackInfo(
            info[0],
            info[1],
            ""
        )
    }
}
