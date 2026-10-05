package common.beatback.levels.info

record TrackInfo(String author, String name, String ext) {
    String format() {
        return "${author()} - ${name()}"
    }
}
