package org.firstinspires.ftc.teamcode.fatamorgana;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.drive;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriSubsystem.yuri;

import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.fatamorgana.api.telemetry.drawing.Drawing;
import org.firstinspires.ftc.teamcode.fatamorgana.api.telemetry.MultipleTelemetry;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.AllianceColour;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.FataOpMode;
import org.firstinspires.ftc.teamcode.fatamorgana.api.robot.FataRobot;

import utility.actionbase.ActionScheduler;

public class FataMain {
    private static FataOpMode currentOpMode;
    private static AllianceColour allianceColour;
    private static ActionScheduler actionScheduler = new ActionScheduler();
    private static final FataRobot robot = new FataRobot();

    private static Drawing drawing = new Drawing();

//    private static PoseHistory poseHistory;

    public static FataOpMode getCurrentOpMode() {
        return currentOpMode;
    }

    public static Telemetry getTelemetry() {
        return currentOpMode.telemetry;
    }

    public static Gamepad getGamepad1() {
        return currentOpMode.gamepad1;
    }

    public static Gamepad getGamepad2() {
        return currentOpMode.gamepad2;
    }

    public static AllianceColour getAllianceColour() {
        return allianceColour;
    }

    public static void setAllianceColor(AllianceColour allianceColour) {
        FataMain.allianceColour = allianceColour;
    }

    public static ActionScheduler getActionScheduler() {
        return actionScheduler;
    }

    public static void init(FataOpMode opMode) {
        actionScheduler.clear();

        currentOpMode = opMode;

        currentOpMode.telemetry = new MultipleTelemetry(
                PanelsTelemetry.INSTANCE.getFtcTelemetry(),
                currentOpMode.telemetry
        );

        robot.init();

    }

    public static void initLoop() {
        actionScheduler.update();

        robot.initLoop();
//        PanelsTelemetry.INSTANCE.getTelemetry().update(currentOpMode.telemetry);
    }

    public static void play() {
        robot.play();
    }

    public static void loop() {
        actionScheduler.update();

        robot.loop();

        drawing.drawRobot(drive().x(), drive().y(), Math.toRadians(drive().getHeading()));
        drawing.drawTarget(drive().getTarget().x(), drive().getTarget().y());
        drawing.update();
//        PanelsTelemetry.INSTANCE.getTelemetry().update(currentOpMode.telemetry);
    }

    public static void stop() {
        actionScheduler.clear();

        robot.stop();

        currentOpMode = null;
    }

}
