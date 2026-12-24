package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

@Configurable
public class TurretConstants {
    public static Pose testPose = new Pose(72,0,0);
    public static double debug = -1.0;
    public static double frontOffset = 0.0;
    public static double backOffset = 0.0;

    public static double maxDeg = -348;
    public static double minDeg = -30;
    public static double overrideTarget = -1;
    public static double turretOffset = 0;
    public static double maxTick = 0.91;
    public static double servoDelay = 0.0;
}
