package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.talaop;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.flower.FlowerSubsystem.flower;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriSubsystem.yuri;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.FataOpMode;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.flower.FlowerPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeServoPose;

@TeleOp
public class inspection extends FataOpMode {
    @Override
    protected void onInit() {
       flower().setTarget(FlowerPose.UP);
       intake().setIntakePose(IntakeServoPose.UP);
       yuri().setENum(0);
    }

    @Override
    protected void initLoop() {

    }

    @Override
    protected void onPlay() throws InterruptedException {

    }

    @Override
    protected void onLoop() {

    }

    @Override
    protected void onStop() {

    }
}
