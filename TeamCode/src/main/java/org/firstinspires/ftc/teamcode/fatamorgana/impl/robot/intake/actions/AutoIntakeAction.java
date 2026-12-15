package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeConstants.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeServoPose.INTAKE;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.setIntake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.setIntakePose;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.setTransfer;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeConstants;

import utility.actionbase.runners.ParallelActionRunner;
public class AutoIntakeAction extends ParallelActionRunner {
    AutoIntakeAction(){
        super(
                setIntakePose(INTAKE),

                intake().floatTransfer(),

                setIntake(intakeSpeed),

                setTransfer(transferIntakeSpeed)
        );
    }
}
