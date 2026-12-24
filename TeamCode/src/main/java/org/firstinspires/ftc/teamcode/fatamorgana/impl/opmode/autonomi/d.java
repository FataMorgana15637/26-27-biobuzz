package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.autonomi;

import static com.pedropathing.api.Paths.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.drive;

import static utility.actionbase.actions.Actions.simply;
import static utility.actionbase.actions.Actions.waitUntil;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.AllianceColour;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.FataOpMode;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveConstants;

//@Autonomous
public class d extends FataOpMode {

    private Path path;

    @Override
    protected void onInit() {
        FataMain.setAllianceColor(AllianceColour.RED);
    }

    @Override
    protected void initLoop() {
    }

    @Override
    protected void onPlay() {
        drive().setPose(new Pose(72, 72, Math.toRadians(90)));

        drive().follow(way.firstIntake())
                .schedule();

    }

    @Override
    protected void onLoop() {
    }

    @Override
    protected void onStop() {
    }

    public static class way {

        private static final PoseFactory poseFactory = PoseFactory.degrees();

        private static final Pose start = poseFactory.of(72, 72, 90);
        private static final Pose firstIntake = poseFactory.of(72, 100, 90);


        public static Path firstIntake() {
            return Paths.line(start, firstIntake).constant(90);
        }
    }
}

