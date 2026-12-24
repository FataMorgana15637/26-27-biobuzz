package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeConstants.servoDebug;
import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeConstants.waitTime;
import static utility.actionbase.actions.Actions.simply;

import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.motors.MotorGroup;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.opmode.OpModeType;
import org.firstinspires.ftc.teamcode.fatamorgana.api.robot.hardware.Subsystem;

import utility.actionbase.Action;

public class IntakeSubsystem extends Subsystem {
    private MotorEx intakeMotor;
    private MotorEx intakeMotorUp;
    private MotorGroup intakeMotors;
    private MotorEx transferMotor;
    private ServoEx intakeServo;
    private DigitalChannel beamBreak;
    private DigitalChannel intakeBeamBack;
    private DigitalChannel outtakeBeamTop;
    private DigitalChannel outtakeBeamBottom;
    private double intakePower = 0.0, transferPower = 0.0, upIntakePower = 0.0;
    private IntakeServoPose intakePose = IntakeServoPose.INIT;
    private int ballCount = 0;
    private boolean intakeBeamState = false, outtakeBeamState = false;
    private boolean lastResult = false;
    private boolean wasLastDetected = false;
    private final ElapsedTime elapsedTime = new ElapsedTime();
    private boolean intakeStop = false;

    private static final IntakeSubsystem intake = new IntakeSubsystem();

    public static IntakeSubsystem intake() {
        return intake;
    }

    @Override
    public void hardwareInit() {
        intakeMotor = getDcMotorEx("intake");
//        intakeMotorUp = getDcMotorEx("upIntake");
        intakeMotors = new MotorGroup(intakeMotor/*, intakeMotorUp*/);
        transferMotor = getDcMotorEx("transfer");
        intakeMotor.setCachingTolerance(0.1);
//        intakeMotorUp.setCachingTolerance(0.1);
        transferMotor.setCachingTolerance(0.1);

        intakeServo = getServo("intakeServo");

        beamBreak = getDigitalChannel("beamBreak");
//        intakeBeamBack = getDigitalChannel("intakeBeamBack");
//        outtakeBeamBottom = getDigitalChannel("outtakeBeamBack", false);
//        outtakeBeamTop = getDigitalChannel("outtakeBeamBack", false);

        intakeMotor.setInverted(true);
//        intakeMotorUp.setInverted(true);
        transferMotor.setInverted(true);
    }

    @Override
    public void opModeInit() {

    }

    @Override
    public void initLoop() {
        if (FataMain.getCurrentOpMode().getType() == OpModeType.AUTONOMOUS) servoUpdate().schedule();
    }

    @Override
    public void play() {

    }

    @Override
    public void loop() {
        intakeUpdate().schedule();
        servoUpdate().schedule();
        beamUpdate().schedule();
        telemtryUpdate().schedule();
    }

    @Override
    public void stop() {

    }

    public void setIntakePower(double power) { intakePower = power; }

    public void setUpIntake(double power) { upIntakePower = power; }

    public void setTransferPower(double power) {
        transferPower = power;
    }

    public double getIntakePower() {
        return intakePower;
    }

    public double getUpIntakePower() { return upIntakePower; }

    public double getTransferPower() { return transferPower; }

    public void setIntakePose(IntakeServoPose intakePose) {
        this.intakePose = intakePose;
    }

    public IntakeServoPose getIntakePose() {
        return intakePose;
    }

    private Action servoUpdate() {
        return simply(() -> intakeServo.set(servoDebug == -1 ?
                intakePose.pose.get() : servoDebug));
    }

    private Action intakeUpdate() {
        return simply(() -> {
            intakeMotors.set(getIntakePower());
            transferMotor.set(getTransferPower());
        });
    }

    private Action beamUpdate() {
        return simply(() -> {
            intakeBeamState = beamBreak.getState();
            if (!intakeBeamState) {
                wasLastDetected = false;
                ballCount = 0;
                return;
            }

            if (!wasLastDetected){
                elapsedTime.reset();
                wasLastDetected = true;
            }

            ballCount = elapsedTime.milliseconds() >= waitTime ? 4 : 0;
        });
    }
    public Action empty() {
        return simply(() -> ballCount = 0);
    }

    public boolean isEmpty() {
        return ballCount == 0;
    }

    public boolean isFull() {
        return ballCount == 4;
    }

    public int getBallCount() {
        return ballCount;
    }

    public Action brakeTransfer() {
        return simply(() ->
                transferMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE)
        );
    }
    public Action floatTransfer() {
        return simply(() ->
                transferMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT)
        );
    }
    public double getTransferAmp(){
        return transferMotor.getCurrent(CurrentUnit.AMPS);
    }

    private Action telemtryUpdate(){
        return simply(() -> {
            FataMain.getTelemetry().addData("intakeTarget", intakePower);
            FataMain.getTelemetry().addData("beamFrontState", beamBreak.getState());
            FataMain.getTelemetry().addData("ball count", ballCount);
            FataMain.getTelemetry().addData("transfer", transferMotor.getCurrent(CurrentUnit.AMPS));
        });
    }

    public boolean getIntakeStop(){
        return intakeStop;
    }

    public Action setIntakeStop(boolean intakeStop) {
        return simply(() -> this.intakeStop = intakeStop);
    }
}
