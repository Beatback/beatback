package common.beatback.levels.info

record TrackInfo(String author, String name, String ext) {
    final static def DEFAULT = new TrackInfo("???", "???", "")

    String format() {
        return "${author()} - ${name()}"
    }
}
