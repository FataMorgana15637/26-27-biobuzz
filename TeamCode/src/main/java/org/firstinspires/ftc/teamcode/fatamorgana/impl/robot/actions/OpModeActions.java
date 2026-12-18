package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions;

import utility.actionbase.Action;

public class OpModeActions {
    public static Action vibrate(int duration){
        return new Vibrate(duration);
    }
}
