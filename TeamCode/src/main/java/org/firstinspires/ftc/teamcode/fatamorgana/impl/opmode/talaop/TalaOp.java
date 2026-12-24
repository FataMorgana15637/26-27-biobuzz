package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.talaop;

import static org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.gamepad.GamepadFactory.button;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions.RobotActions.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.drive;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.flower.FlowerSubsystem.flower;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeServoPose.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretMode.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretSubsystem.turret;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.YuriState.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriSubsystem.yuri;

import static utility.actionbase.Action.empty;
import static utility.actionbase.actions.Actions.delay;
import static utility.actionbase.actions.Actions.observe;
import static utility.actionbase.actions.Actions.simply;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.AllianceColour;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.FataOpMode;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions.OpModeActions;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveConstants;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.flower.FlowerPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeServoPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretConstants;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriConstants;

@TeleOp
public class TalaOp extends FataOpMode {
    @Override
    protected void onInit() {
        FataMain.setAllianceColor(AllianceColour.RED);
        flower().setTarget(FlowerPose.UP);
        intake().setIntakePose(INIT);
    }

    @Override
    protected void initLoop() {

    }

    @Override
    protected void onPlay() {
        drive().setPose(drive().getLastPose());

        button(() -> gamepad1.right_bumper).whenPressed(() ->
                turret().setTurretMode(SCORE)
                                .also(observe(
                                        () -> yuri().getYuriState() == SEPARATE,
                                        () -> separateTransfer(),
                                        () -> empty()
                                ))
                        .then(separateIntake())
        ).create();

//        button(() -> gamepad1.left_bumper).whenPressed(() ->
        /*        turret().setTurretMode(PASS)
                        .also(observe(
                                () -> yuri().getYuriState() == SEPARATE,
                                () -> separateTransfer(),
                                () -> empty()
                        ))
        ).whenReleased(() -> observe(
                () -> yuri().getYuriState() == SEPARATE,
                () -> empty(),
                () -> turret().setTurretMode(SCORE)
        )*/

//        );

        button(() -> gamepad1.circle && !gamepad1.dpad_left).whenPressed(
                () -> intake().setIntakeStop(true)
                        .also(IntakeActions.stop())
                        .also(flower().setTarget(FlowerPose.UP))
        ).create();

        button(() -> gamepad1.cross && !gamepad1.dpad_down).whenPressed(
                () -> simply(() -> intake().setIntakePose(UP))
                        .also(flower().setTarget(FlowerPose.UP))
        ).create();

        button(() -> gamepad1.square).whenPressed(
                () -> observe(
                        () -> flower().getFlowerPose() == FlowerPose.INTAKE,
                        () -> flower().setTarget(FlowerPose.UP),
                        () -> flower().setTarget(FlowerPose.INTAKE)
                                        .also(intake().setIntakeStop(false))
                                        .also(IntakeActions.setIntakePose(Flower))
                                        .then(separateIntake())
                )
        ).create();

        button(() -> gamepad1.right_trigger > 0.3).whenPressed(() ->
                intake().setIntakeStop(false)
                        .then(separateIntake())
                        .then(OpModeActions.vibrate(100))
        ).create();

        button(() -> gamepad1.share).whenPressed(() ->
                drive().resetHeading(Math.toRadians(0))
        ).create();

        button(() -> gamepad1.triangle).whenPressed(() ->
                stopperUnstuck()
        ).create();

        button(() -> gamepad1.circle && gamepad1.dpad_left).whenPressed(() ->
                simply(() -> {
                    TurretConstants.overrideTarget = 180;
                    drive().setFieldOriented(false);
                })
        );

        button(() -> gamepad1.circle && gamepad1.dpad_left).whenPressed(() ->
                simply(() -> {
                    yuri().setENum(2060);
                    turret().setENum(180);
                    drive().setFieldOriented(false);
                })
        );

        button(() -> gamepad1.cross && gamepad1.dpad_down).whenPressed(() ->
                simply(() -> {
                 drive().setPose(new Pose(DriveConstants.robotWidth/2, 141.5 - DriveConstants.robotLength/2, Math.toRadians(0)));
                })
        ).create();

        button(() -> gamepad1.dpad_up).whenPressed(() ->
                yuri().offsetUp()
        ).create();

        button(() -> gamepad1.dpad_down && ! gamepad1.cross).whenPressed(() ->
                yuri().offsetDown()
        ).create();
    }

    @Override
    protected void onLoop() {
        double mult = FataMain.getAllianceColour() == AllianceColour.BLUE ? 1 : -1;
        mult *= gamepad1.right_trigger_pressed ? 0.3 : 1;
        drive().TeleOpDrive(
                gamepad1.left_stick_y * mult,
                gamepad1.left_stick_x * mult,
                gamepad1.right_stick_x * mult
        );
//        if (drive().stationery() && yuri().isInVelocity(20)){
//            OpModeActions.vibrate(50);
//        }


    }

    @Override
    protected void onStop() {

    }
}