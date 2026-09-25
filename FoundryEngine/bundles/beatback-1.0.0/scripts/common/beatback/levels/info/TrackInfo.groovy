package common.beatback.levels.info

record TrackInfo(String author, String name) {
    String format() {
        return "${author()} - ${name()}"
    }
}
