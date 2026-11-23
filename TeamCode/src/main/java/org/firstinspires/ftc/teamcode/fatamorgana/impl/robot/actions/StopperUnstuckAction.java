package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.*;

import static utility.actionbase.actions.Actions.delay;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.StopperPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.yuriactions.YuriActions;

import utility.actionbase.runners.SequentialActionRunner;

public class StopperUnstuckAction extends SequentialActionRunner {
    StopperUnstuckAction(){
        super(
                stopperUnstuck(),
                YuriActions.setStopper(StopperPose.FLOW).also(stopperUnstuck()).after(100 ),
                delay(500),
                intake().setIntakeStop(false)
        );
    }
}
