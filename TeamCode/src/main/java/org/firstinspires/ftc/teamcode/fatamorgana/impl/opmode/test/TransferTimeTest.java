package org.firstinspires.ftc.teamcode.fatamorgana.impl.opmode.test;

import static org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.gamepad.GamepadFactory.button;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.FataOpMode;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.actions.RobotActions;

public class TransferTimeTest extends FataOpMode {
    private ElapsedTime elapsedTime = new ElapsedTime();
    @Override
    protected void onInit() {

    }

    @Override
    protected void initLoop() {

    }

    @Override
    protected void onPlay() {
        button(() -> gamepad1.right_bumper).whenPressed(() ->

                        RobotActions.separateTransfer()
                ).create();

    }

    @Override
    protected void onLoop() {

    }

    @Override
    protected void onStop() {

    }


}
