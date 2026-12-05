
package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.talaop;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriConstants.tuningVoltage;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.controllers.FeedForwardController;

@Configurable
@TeleOp(name = "Yuri Flywheel Tuner", group = "Tuning")
public class YuriFlywheelTuner extends LinearOpMode {

    public static double targetVelocity = 0;

    public static double kS = 0;
    public static double kV = 0;
    public static double kP = 0;
    public static double kI = 0;
    public static double kD = 0;

    private static final double INTEGRAL_LIMIT = 100000;
    private static final double MAX_POWER = 1.0;

    @Override
    public void runOpMode() {

        MotorEx flywheel = hardwareMap.get(DcMotorEx.class, "yuri");

        VoltageSensor voltageSensor =
                hardwareMap.voltageSensor.iterator().next();

        flywheel.setRunMode(Motor.RunMode.RawPower);
        flywheel.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT);

        // Capture the reference voltage during initialization.
        final double tuningVoltage = voltageSensor.getVoltage();

        FeedForwardController controller = new FeedForwardController(
                () -> kS,
                () -> kV,
                () -> kP,
                () -> kI,
                () -> kD
        );

        controller.setCurrentVelocity(flywheel::getVelocity);

        telemetry.addData("Status", "Initialized");
        telemetry.addData("Tuning voltage", tuningVoltage);
        telemetry.update();

        waitForStart();

        controller.reset();

        boolean wasRunning = false;

        while (opModeIsActive()) {
            double target = targetVelocity;
            double velocity = flywheel.getVelocity();
            double batteryVoltage = voltageSensor.getVoltage();

            if (target == 0) {
                flywheel.set(0);
                controller.reset();
            }

            else {
                controller.setCurrentVelocity(() -> velocity);

                double output = controller.update(() -> target);

                 batteryVoltage = FataMain.getCurrentOpMode()
                        .hardwareMap.voltageSensor.iterator().next().getVoltage();

                double compensatedOutput = output * (tuningVoltage / batteryVoltage);

                flywheel.set(compensatedOutput);
            }
        }

            telemetry.addData("Target velocity", targetVelocity);
            telemetry.addData("Measured velocity", );
            telemetry.addData("Error", target - velocity);

            telemetry.addData("Controller output", output);
            telemetry.addData("Compensated output", compensatedOutput);

            telemetry.addData("Battery voltage", batteryVoltage);
            telemetry.addData("Tuning voltage", tuningVoltage);

            telemetry.addData("kS", kS);
            telemetry.addData("kV", kV);
            telemetry.addData("kP", kP);
            telemetry.addData("kI", kI);
            telemetry.addData("kD", kD);

            telemetry.update();

            idle();
        }

        flywheel.setPower(0);
    }
}
