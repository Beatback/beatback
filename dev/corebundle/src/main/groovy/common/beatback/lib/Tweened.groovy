package common.beatback.lib

class Tweened {
    double val
    double oldVal
    double newVal

    int tick = -1
    int duration
    Closure easing

    Tweened(double initVal, int duration, Closure easing) {
        this.val = initVal
        this.duration = duration
        this.easing = easing
    }

    void set(double newVal) {
        tick = 0
        oldVal = val
        this.newVal = newVal
    }
    void set(double newVal, int duration) {
        set(newVal)
        this.duration = duration
    }
    void tick() {
        if (tick < 0 || tick > duration) return
        else if (tick == duration) {
            val = newVal
            tick++
            return
        }

        val = oldVal + ((newVal - oldVal) * easing(tick / duration))
        tick++
    }
}
