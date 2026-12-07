package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.autonomi;

import static com.pedropathing.api.Paths.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.drive;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem.follower;

import static utility.actionbase.actions.Actions.simply;
import static utility.actionbase.actions.Actions.waitUntil;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.drivebase.HDrive;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.AllianceColour;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.FataOpMode;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveConstants;

@Autonomous
public class Red extends FataOpMode {
    private Paths paths;

    @Override
    protected void onInit() {
        FataMain.setAllianceColor(AllianceColour.RED);
        drive().setPose(new Pose(55, DriveConstants.robotWidth / 2, Math.toRadians(180)));
    }

    @Override
    protected void initLoop() {
    }

    @Override
    protected void onPlay() {
        simply(() -> {
            FataMain.setAllianceColor(AllianceColour.RED);

            // first intake

            drive().follow(firstIntake());
        })
                .then(waitUntil(() -> !drive().isBosy()))
                .then(simply(() -> {
                    drive().follow(secShoot());
                }))
                        .then(simply(() -> {
                            waitUntil(() -> !drive().isBosy());
                        }))
                        .then(simply(() -> {
                            drive().follow(secIntake());
                        }));


//        // sec intake
//        drive().follow(secIntake());
//        waitUntil(() -> !drive().isBosy());


    }

    @Override
    protected void onLoop() {
    }

    @Override
    protected void onStop() {
    }


    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55, 5.3, 180);
    private final Pose firstIntake = poseFactory.of(7.2072, 5.4843, 180);
    private final Pose secShoot = poseFactory.of(47, 123.4, 90);
    private final Pose secShootControl1 = poseFactory.of(29, 4, 0);
    private final Pose secShootControl2 = poseFactory.of(32.5, 110, 0);
    private final Pose secShootSegment1Heading = poseFactory.of(47, 123.4, 180);
    private final Pose secShootSegment2Start = poseFactory.of(47, 123.4, 180);
    private final Pose secShootSegment2End = poseFactory.of(47, 123.4, 90);
    private final Pose secShootSegment4Start = poseFactory.of(47, 123.4, 68.3416);
    private final Pose secShootSegment4End = poseFactory.of(47, 123.4, 90);
    private final Pose secIntakeStart = poseFactory.of(47, 123.4, 90);
    private final Pose secIntake = poseFactory.of(47, 129.5, 90);
    private final Pose goToThirdIntake = poseFactory.of(17, 47, 180);
    private final Pose goToThirdIntakeControl1 = poseFactory.of(35.6, 110, 0);
    private final Pose goToThirdIntakeSegment1Heading = poseFactory.of(17, 47, 90);
    private final Pose goToThirdIntakeSegment2Start = poseFactory.of(17, 47, 90);
    private final Pose goToThirdIntakeSegment2End = poseFactory.of(17, 47, 180);
    private final Pose thirdIntake = poseFactory.of(13, 47, 180);
    private final Pose thirdShoot = poseFactory.of(47, 117.7, -111.598);
    private final Pose thirdShootControl1 = poseFactory.of(25.1, 45.8, 0);
    private final Pose thirdShootControl2 = poseFactory.of(31.6, 78.8, 0);
    private final Pose auraFarming = poseFactory.of(6, 118, 90);
    private final Pose auraFarmingControl1 = poseFactory.of(59, 97, 0);
    private final Pose auraFarmingSegment1Start = poseFactory.of(6, 118, 0);
    private final Pose auraFarmingSegment1End = poseFactory.of(6, 118, 90);

    public Path firstIntake() {
        return Paths.line(start, firstIntake).linear(start, firstIntake);
    }

    public Path secShoot() {
        return Paths.curve(firstIntake, secShootControl1, secShootControl2, secShoot).heading(Interpolator.piecewise().until(0.04, Interpolator.constant(secShootSegment1Heading)).until(0.3, Interpolator.linear(secShootSegment2Start, secShootSegment2End)).until(0.9315, Interpolator.tangent).until(1, Interpolator.linear(secShootSegment4Start, secShootSegment4End)));
    }

    public Path secIntake() {
        return Paths.line(secIntakeStart, secIntake).linear(secIntakeStart, secIntake);
    }

    public Path goToThirdIntake() {
        return Paths.curve(secIntake, goToThirdIntakeControl1, goToThirdIntake).heading(Interpolator.piecewise().until(0.1075, Interpolator.constant(goToThirdIntakeSegment1Heading)).until(1, Interpolator.linear(goToThirdIntakeSegment2Start, goToThirdIntakeSegment2End)));
    }

    public Path thirdIntake() {
        return Paths.line(goToThirdIntake, thirdIntake).tangent();
    }

    public Path thirdShoot() {
        return Paths.curve(thirdIntake, thirdShootControl1, thirdShootControl2, thirdShoot).heading(Interpolator.piecewise().until(1, Interpolator.tangent.reverse()));
    }

    public Path auraFarming() {
        return Paths.curve(thirdShoot, auraFarmingControl1, auraFarming).heading(Interpolator.piecewise().until(1, Interpolator.linear(auraFarmingSegment1Start, auraFarmingSegment1End).reverse()));
    }


}