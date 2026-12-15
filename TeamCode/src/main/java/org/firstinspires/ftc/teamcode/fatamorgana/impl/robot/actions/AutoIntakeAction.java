package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.StopperPose.*;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.actions.IntakeActions;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriConstants;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums.StopperPose;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.yuriactions.YuriActions;

import utility.actionbase.runners.ParallelActionRunner;

public class AutoIntakeAction extends ParallelActionRunner{
    public AutoIntakeAction() {
        super(
                YuriActions.setStopper(STOP),

                IntakeActions.autoIntakeAction()
        );
    }
}
