package io.github.profetgit.veinminer.core;

/**
 * Before 1.20.5 the game has no small gust. The server sends a poof with this speed instead: a client with the mod draws the gust,
 * any other client sees the plain poof (the speed is too small to move it).
 */
public final class GustMark {
    public static final float SPEED = 1.0E-20f;

    private GustMark() {
    }
}
