//
//package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.talaop;
//
//import com.bylazar.configurables.annotations.Configurable;
//import com.bylazar.telemetry.PanelsTelemetry;
//import com.bylazar.telemetry.TelemetryManager;
//
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.hardware.VoltageSensor;
//
//import com.seattlesolvers.solverslib.hardware.motors.Motor;
//import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
//
//import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.controllers.FeedForwardController;
//
//@Configurable
//@TeleOp(name = "Yuri Flywheel Tuner", group = "Tuning")
//public class YuriFlywheelTuner extends LinearOpMode {
//
//    public static double targetVelocity = 0;
//
//    public static double kS = 0;
//    public static double kV = 0;
//    public static double kP = 0;
//    public static double kI = 0;
//    public static double kD = 0;
//
//    private static final double INTEGRAL_LIMIT = 100000;
//    private static final double MAX_POWER = 1.0;
//
//    @Override
//    public void runOpMode() {
//
//        TelemetryManager panelsTelemetry =
//                PanelsTelemetry.INSTANCE.getTelemetry();
//
//        MotorEx flywheel = new MotorEx(hardwareMap, "yuri");
//
//        VoltageSensor voltageSensor =
//                hardwareMap.voltageSensor.iterator().next();
//        flywheel.setRunMode(Motor.RunMode.RawPower);
//        flywheel.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT);
//
//        final double tuningVoltage = voltageSensor.getVoltage();
//
//        FeedForwardController controller = new FeedForwardController(
//                () -> kS,
//                () -> kV,
//                () -> kP,
//                () -> kI,
//                () -> kD
//        );
//
//        controller.setCurrentVelocity(flywheel::getVelocity);
//
//        panelsTelemetry.addData("Status", "Initialized");
//        panelsTelemetry.addData("Tuning voltage", tuningVoltage);
//        panelsTelemetry.update(telemetry);
//
//        waitForStart();
//
//        controller.reset();
//
//        boolean wasRunning = false;
//
//        while (opModeIsActive()) {
//
//            double target = targetVelocity;
//            double velocity = flywheel.getVelocity();
//            double batteryVoltage = voltageSensor.getVoltage();
//
//            double output = 0;
//            double compensatedOutput = 0;
//
//            if (target == 0) {
//
//                flywheel.set(0);
//
//                if (wasRunning) {
//                    controller.reset();
//                }
//
//                wasRunning = false;
//
//            } else {
//
//                if (!wasRunning) {
//                    controller.reset();
//                    wasRunning = true;
//                }
//
//                output = controller.update(() -> target);
//
//                if (batteryVoltage > 0) {
//                    compensatedOutput =
//                            output * (tuningVoltage / batteryVoltage);
//
//                    compensatedOutput = Math.max(0,
//                            Math.min(1, compensatedOutput));
//
//                    flywheel.set(compensatedOutput);
//                } else {
//                    flywheel.set(0);
//                }
//            }
//
//            panelsTelemetry.addData("Target velocity", target);
//            panelsTelemetry.addData("Measured velocity", velocity);
//            panelsTelemetry.addData("Error", target - velocity);
//
//            panelsTelemetry.addData("Controller output", output);
//            panelsTelemetry.addData("Compensated output", compensatedOutput);
//
//            panelsTelemetry.addData("Battery voltage", batteryVoltage);
//            panelsTelemetry.addData("Tuning voltage", tuningVoltage);
//
//            panelsTelemetry.addData("kS", kS);
//            panelsTelemetry.addData("kV", kV);
//            panelsTelemetry.addData("kP", kP);
//            panelsTelemetry.addData("kI", kI);
//            panelsTelemetry.addData("kD", kD);
//
//            panelsTelemetry.update(telemetry);
//
//            idle();
//        }
//
//        flywheel.set(0);
//    }
//}
