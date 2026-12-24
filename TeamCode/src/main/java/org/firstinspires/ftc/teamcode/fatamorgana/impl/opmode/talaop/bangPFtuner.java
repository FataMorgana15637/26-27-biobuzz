package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.talaop;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.motors.MotorGroup;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.controllers.BangPFController;

@TeleOp
@Configurable
public class bangPFtuner extends LinearOpMode {

    public static double kp = 0.0014;
    public static double kd = 0.000004;
    public static double alpha = 0.4;
    public static double kv = 0.000395;
    public static double ks = 0.064;
    public static double pidSwitch = 60;

    public static double power = 1.0;
    public static double override = -1;
    public BangPFController pfController = new BangPFController(
            () -> kp,
            () -> kd,
            () -> alpha,
            () -> kv,
            () -> ks,
            () -> pidSwitch
    );

    ElapsedTime elapsedTime = new ElapsedTime();
    public static double target = 0;

    @Override
    public void runOpMode() throws InterruptedException {
        MotorEx motor = new MotorEx(hardwareMap, "yuri");
        MotorEx motorTwo = new MotorEx(hardwareMap, "yuriTwo");
        motorTwo.setInverted(true);
        motorTwo.setRunMode(Motor.RunMode.RawPower);
        motor.setRunMode(Motor.RunMode.RawPower);
        MotorGroup motors = new MotorGroup(motor, motorTwo);
        MotorEx intakeMotor = new MotorEx(hardwareMap, "intake");
//        MotorEx intakeMotorUp = new MotorEx(hardwareMap, "upIntake");
        MotorGroup intakeMotors = new MotorGroup(intakeMotor /*intakeMotorUp*/);
        MotorEx transferMotor = new MotorEx(hardwareMap, "transfer");
        intakeMotor.setCachingTolerance(0.1);
//        intakeMotorUp.setCachingTolerance(0.1);
        transferMotor.setCachingTolerance(0.1);

        intakeMotor.setInverted(true);
//        intakeMotorUp.setInverted(true);
        transferMotor.setInverted(true);

        VoltageSensor voltageSensor = hardwareMap.voltageSensor.iterator().next();
        TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        waitForStart();
        while (!isStopRequested()){
            pfController.setCurrentVelocity(motor.getVelocity());
            pfController.setTarget(() -> target);

            motors.set((pfController.update() * 12) / voltageSensor.getVoltage());

            if (gamepad1.right_bumper){
                while (Math.abs(target - motors.getVelocity()) < 20){
                    elapsedTime.reset();
                }
            }else {
                intakeMotors.set(0);
                transferMotor.set(0);
            }
            panelsTelemetry.addData("target", target);
            panelsTelemetry.addData("current", motor.getVelocity());
            panelsTelemetry.addData("ijsa", motor.getVelocity());
            panelsTelemetry.addData("switch", Math.abs(target - motor.getVelocity()) > pidSwitch);
            panelsTelemetry.addData("rawDerivative", pfController.getRawDerivative());
            panelsTelemetry.addData("velocity diff", pfController.getVelocityDifference());
            panelsTelemetry.addData("filtered velocity", pfController.getFilteredDerivative());
            panelsTelemetry.addData("dt", pfController.getDt());
            panelsTelemetry.addData("previous", pfController.getPreviousMeasurement());
            panelsTelemetry.update();
        }

    }
}
