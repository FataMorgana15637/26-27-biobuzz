package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.util.ElapsedTime;

@Configurable
public class IntakeConstants {
    public static double intakeSpeed = 1.0;
    public static double transferSpeed = intakeSpeed;
    public static double transferIntakeSpeed = 0.8;
    public static double outtakeSpeed = -1.0;
    public static double transferOuttakeSpeed = outtakeSpeed;
    public static double stopSpeed = 0.0;
    public static double transferStopSpeed = stopSpeed;
//
    public static double servoInit = 0.44;
    public static double servoIntake = 0.29;
    public static double servoUp = 0.34 ;
    public static double servoFlower = 0.32;
    public static double servoDebug = -1;
    public static double holdSpeed = 0.4;
    public static int waitTime = 1000;
    public static double ampSwitch = 6.5;
}
