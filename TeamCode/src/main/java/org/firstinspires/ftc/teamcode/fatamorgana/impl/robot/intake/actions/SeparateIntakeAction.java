package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeConstants.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeServoPose.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.*;

import static utility.actionbase.actions.Actions.observe;
import static utility.actionbase.actions.Actions.perpetually;
import static utility.actionbase.actions.Actions.repeatUntil;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeConstants;

import utility.actionbase.runners.SequentialActionRunner;

public class SeparateIntakeAction extends SequentialActionRunner {
    SeparateIntakeAction() {
        super(
                setIntakePose(INTAKE),

                intake().floatTransfer(),

                repeatUntil(
                        () -> intake().isFull() || intake().getIntakeStop(),

                        () -> setIntake(intakeSpeed)

                        ).also(
                        repeatUntil(
                                () -> intake().getTransferAmp() > IntakeConstants.ampSwitch || intake().getIntakeStop(),
                                () -> setTransfer(transferIntakeSpeed)
                        ).then(
                                setTransfer(stopSpeed)
                        )
                ),

                setIntake(stopSpeed)
                        .also(intake().brakeTransfer())
                        .also(setIntakePose(INIT))
        );
    }
}
