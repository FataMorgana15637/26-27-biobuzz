package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeConstants.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.setIntake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.setTransfer;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriSubsystem.yuri;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeConstants;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.StopperPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.yuriactions.YuriActions;

import utility.actionbase.runners.ParallelActionRunner;

public class IntakeTransferStopAction extends ParallelActionRunner {
    IntakeTransferStopAction(){
        super(
                intake().setIntakeStop(true),
                setIntake(stopSpeed),
                setTransfer(stopSpeed),
                YuriActions.setStopper(StopperPose.STOP)
        );
    }
}
