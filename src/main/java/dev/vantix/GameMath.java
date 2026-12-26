package dev.vantix;

/** Angles are in degrees, Minecraft convention: yaw 0 looks to +Z, positive pitch looks down, Y is up. */
public final class GameMath {
    public static float wrapDegrees(float a) {
        a %= 360.0f;
        if (a >= 180.0f) a -= 360.0f;
        if (a < -180.0f) a += 360.0f;
        return a;
    }

    public static float approach(float current, float target, float maxStep) {
        float delta = wrapDegrees(target - current);
        return current + Math.max(-maxStep, Math.min(maxStep, delta));
    }

    /** Returns {yaw, pitch} that look along the offset. */
    public static float[] anglesTo(double dx, double dy, double dz) {
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
        return new float[] {wrapDegrees(yaw), pitch};
    }

    /** Returns {screenX, screenY}, or null for points behind the camera. fov is vertical. */
    public static double[] project(double dx, double dy, double dz, float yaw, float pitch,
                                   double fov, int width, int height) {
        double y = Math.toRadians(yaw);
        double p = Math.toRadians(pitch);
        double fx = -Math.sin(y) * Math.cos(p), fy = -Math.sin(p), fz = Math.cos(y) * Math.cos(p);
        double rx = -Math.cos(y), rz = -Math.sin(y);
        double ux = -rz * fy, uy = rz * fx - rx * fz, uz = rx * fy;
        double depth = dx * fx + dy * fy + dz * fz;
        if (!(depth > 0.05)) return null;
        double side = dx * rx + dz * rz;
        double up = dx * ux + dy * uy + dz * uz;
        double scale = (height / 2.0) / Math.tan(Math.toRadians(fov) / 2.0);
        return new double[] {width / 2.0 + side / depth * scale, height / 2.0 - up / depth * scale};
    }

    /** Returns {right, forward} of a horizontal offset relative to the view yaw. */
    public static double[] radar(double dx, double dz, float yaw) {
        double y = Math.toRadians(yaw);
        return new double[] {-dx * Math.cos(y) - dz * Math.sin(y), -dx * Math.sin(y) + dz * Math.cos(y)};
    }
}
