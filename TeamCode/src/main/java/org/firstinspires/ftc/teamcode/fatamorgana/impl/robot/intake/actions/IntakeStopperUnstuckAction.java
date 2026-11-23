package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.setIntake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.setTransfer;

import utility.actionbase.runners.ParallelActionRunner;

public class IntakeStopperUnstuckAction extends ParallelActionRunner {
    IntakeStopperUnstuckAction(){
        super(
                intake().setIntakeStop(true),
                setIntake(-1),
                setTransfer(-1)
        );
    }
}
