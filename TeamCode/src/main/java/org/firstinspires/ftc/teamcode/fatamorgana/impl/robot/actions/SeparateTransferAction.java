package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem.intake;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.StopperPose.*;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.yuriactions.YuriActions.*;

import static utility.actionbase.actions.Actions.delay;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions;

import utility.actionbase.runners.SequentialActionRunner;

public class SeparateTransferAction extends SequentialActionRunner {
    SeparateTransferAction() {
        super(
                setStopper(FLOW),

                IntakeActions.setTransfer(1).also(transfer()).after(50),

                intake().empty(),

                delay(600),

                setStopper(STOP).also(intake().setIntakeStop(false))


        );
    }
}
