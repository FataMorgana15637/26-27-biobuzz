package org.firstinspires.ftc.teamcode.fatamorgana.api.robot;

import com.qualcomm.hardware.lynx.LynxModule;

import org.firstinspires.ftc.teamcode.fatamorgana.FataMain;
import org.firstinspires.ftc.teamcode.fatamorgana.api.robot.hardware.Subsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.drive.DriveSubsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.flower.FlowerSubsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.intake.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.turret.TurretSubsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.vision.arducam.ArducamSubsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.vision.lamlam.LamlamSubsystem;
import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriSubsystem;

import java.util.List;

public class FataRobot {
    private final Subsystem[] subsystems = {
           IntakeSubsystem.intake(),
            DriveSubsystem.drive(),
            YuriSubsystem.yuri(),
            TurretSubsystem.turret(),
            FlowerSubsystem.flower()
    };

    private List<LynxModule> allHubs;

    public void clearBulkCache(){
        for (LynxModule hub : allHubs) {
            hub.clearBulkCache();
        }
    }

    public void init() {
        allHubs = FataMain.getCurrentOpMode().hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs){
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        for (Subsystem s : subsystems)
            s.hardwareInit();
        for (Subsystem s : subsystems) if (s.isEnabled()) s.opModeInit();
//        PhotonCore.CONTROL_HUB.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
//        PhotonCore.EXPANSION_HUB.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
//        PhotonCore.experimental.setMaximumParallelCommands(8);
//        PhotonCore.PARALLELIZE_SERVOS = false;
    }

    public void initLoop(){
        clearBulkCache();
        for (Subsystem s : subsystems) if (s.isEnabled()) s.initLoop();
    }

    public void play() {
        for (Subsystem s : subsystems) if (s.isEnabled()) s.play();
    }

    public void loop() {
        clearBulkCache();
        for (Subsystem s : subsystems) if (s.isEnabled()) s.loop();
//        PhotonCore.CONTROL_HUB.clearBulkCache();
//        PhotonCore.EXPANSION_HUB.clearBulkCache();
    }

    public void stop() {
        for (Subsystem s : subsystems) if (s.isEnabled()) s.stop();
    }

}
