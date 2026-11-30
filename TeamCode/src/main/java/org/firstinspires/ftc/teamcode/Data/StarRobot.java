package org.firstinspires.ftc.teamcode.Data;

import static com.pedropathing.ivy.groups.Groups.parallel;

import androidx.annotation.NonNull;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Gamepad;

//import org.firstinspires.ftc.teamcode.Mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.Mechanisms.IntakeMechanism;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.drive.DriveCommands;

public class StarRobot implements NextRobot {
    public Alliance alliance;

//    public final Drivetrain drivetrain = new Drivetrain();

    public final IntakeMechanism intakeMechanism = new IntakeMechanism();

    public StarRobot(){}

    public IntakeMechanism getIntakeMechanism() {
        return intakeMechanism;
    }
//    public Turret getTurret() {
//        return turret;
//    }
    public void setAlliance(Alliance alliance) {
        this.alliance = alliance;
    }
    public Alliance getAlliance() {
        return alliance;
    }

//    public void startDrive(Gamepad gamepad1) {
//        DriveCommands.mecanumDrive(
//                drivetrain.frontLeft,
//                drivetrain.frontRight,
//                drivetrain.backLeft,
//                drivetrain.backRight,
//                gamepad1
////                () -> follower.getPose().getHeading() / -> for field centric
//        ).schedule();
//
//    }



    public Command init() {
        return parallel(
                intakeMechanism.initialize()
        );
    }

    @NonNull
    @Override
    public Set<Mechanism> getMechanisms() {
        return Set.of(intakeMechanism /*drivetrain*/);
    }
}

