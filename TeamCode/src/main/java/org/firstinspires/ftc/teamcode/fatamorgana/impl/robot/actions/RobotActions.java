package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions;

public class RobotActions {
    public static ConstantTransferAction constantTransfer() {
        return new ConstantTransferAction();
    }

    public static SeparateTransferAction separateTransfer() {
        return new SeparateTransferAction();
    }

    public static SeparateIntakeAction separateIntake(){
        return new SeparateIntakeAction();
    }

    public static StopperUnstuckAction stopperUnstuck(){
        return new StopperUnstuckAction();
    }

    public static AutoIntakeAction autoIntakeAction(){return new AutoIntakeAction();}
}
