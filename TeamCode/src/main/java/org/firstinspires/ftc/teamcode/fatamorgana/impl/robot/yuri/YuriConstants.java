package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri;

import com.bylazar.configurables.annotations.Configurable;

@Configurable
public class YuriConstants {
//    //ks,kv,ka
//    public static double kS = 1.1759;
//    public static Double kV = 0.0049;
//    public static double kP = 0.0131;
//    public static double kD = 0.00001;
//    public static double kI = 0;
//    public static double tuningVoltage = 12.808;

    public static double kp = 0.0014;
    public static double kd = 0.000004;
    public static double alpha = 0.4;
    public static double kv = 0.000395;
    public static double ks = 0.064;
    public static double pidSwitch = 60;


    public static double overrideTarget = -1;
    public static double maxBangConstants = 1;
    public static double cmToInches = 0.393701;

    public static double hoodDebug = -1;
    public static double hoodOpen = 0.0;
    public static double hoodClosed = 0.2;

    public static double stopperDebug = -1;
    public static double stopperStop = 0.43;
    public static double stopperFlow = 0.52;

    public static double shooterOffsetX = 1.51253;
    public static double shooterOffsetY = 0;
    public static double shooterHeight = 9.7638;
    public static double g = 386.0886;
    public static double minBallVelocity;
    public static double maxBallVelocity;
    public static double passHeightDiff = -shooterHeight;
    public static double hiveHeight = 53.15 * cmToInches;
    public static double passHeight = 0.0;
    public static double passTrajectoryAngle = Math.toRadians(-70);
    public static double scoreTrajectoryAngle = Math.toRadians(-35);
    public static double tolerance = 100;
    public static double hoodMinTicks = 0.105;
    public static double hoodMaxTicks = 0.46;
    public static double hoodMinAngle = Math.toRadians(26);
    public static double hoodMaxAngle = Math.toRadians(46);

    public static double power = 0;
    public static double warmingTarget = 2000.0;
    public static double latency = 0.0;
}
