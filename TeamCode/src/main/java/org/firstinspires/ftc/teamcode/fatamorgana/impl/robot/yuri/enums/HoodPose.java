package org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.enums;

import static org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriSubsystem.yuri;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriConstants;

import java.util.function.Supplier;


public enum HoodPose {
    HOOD_CLOSED(() -> YuriConstants.hoodMinTicks),
    CALC(() -> yuri().getCalcHoodAngle());

    public Supplier<Double> pose;

    HoodPose(Supplier<Double> pose){
        this.pose = pose;
    }
}
