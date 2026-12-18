package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;

import utility.actionbase.actions.SimpleAction;

public class Vibrate extends SimpleAction {
    public Vibrate(int duration){
        super(
                () -> FataMain.getCurrentOpMode().gamepad1.rumble(duration)
        );
    }
}
