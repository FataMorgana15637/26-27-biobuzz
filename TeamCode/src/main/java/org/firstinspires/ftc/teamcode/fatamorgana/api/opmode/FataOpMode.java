package org.firstinspires.ftc.teamcode.fatamorgana.api.opmode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;

public abstract class FataOpMode extends LinearOpMode {
    private final OpModeType type;
    private OpModeStage stage;
    private boolean endOpMode = false;

    public FataOpMode() {
        this.type = OpModeType.getOpModeTypeFor(this);
    }

    @Override
    public void runOpMode() throws InterruptedException {
        // INIT
        stage = OpModeStage.INIT;
        FataMain.init(this);
        init();
        onInit();

        while (opModeInInit()) {
            // INIT_LOOP
            stage = OpModeStage.INIT_LOOP;
            FataMain.initLoop();
            initLoop();
            FataMain.getTelemetry().update();
        }

        waitForStart();

        if (!isStopRequested()) {
            // PLAY
            stage = OpModeStage.PLAY;
            FataMain.play();
            onPlay();
        }

        while (opModeIsActive() && !isStopRequested() && !endOpMode) {
            // LOOP
            stage = OpModeStage.LOOP;
            FataMain.loop();
            onLoop();
            FataMain.getTelemetry().update();

        }

        // STOP
        stage = OpModeStage.STOP;
        FataMain.stop();
        stop();
    }

    protected abstract void onInit();

    protected abstract void initLoop();

    protected abstract void onPlay() throws InterruptedException;

    protected abstract void onLoop();

    protected abstract void onStop();

    public OpModeStage getStage() {
        return stage;
    }

    public OpModeType getType() {
        return type;
    }

    public void endOpMode() {
        endOpMode = true;
    }
}
