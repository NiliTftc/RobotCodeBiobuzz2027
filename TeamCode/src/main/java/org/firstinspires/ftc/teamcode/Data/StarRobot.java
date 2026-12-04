package org.firstinspires.ftc.teamcode.Data;

import static com.pedropathing.ivy.groups.Groups.parallel;

import androidx.annotation.NonNull;

import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Gamepad;

//import org.firstinspires.ftc.teamcode.Mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.Mechanisms.IntakeMechanism;
import org.firstinspires.ftc.teamcode.Mechanisms.TurretLimelightMechanism;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.drive.DriveCommands;

public class StarRobot implements NextRobot {
    public Alliance alliance;
    public void setAlliance(Alliance alliance) {
        this.alliance = alliance;
    }
    public Alliance getAlliance() {
        return alliance;
    }

//    public final Drivetrain drivetrain = new Drivetrain();

    public final IntakeMechanism intakeMechanism = new IntakeMechanism();
    public final TurretLimelightMechanism turretLimelightMechanism = new TurretLimelightMechanism(getAlliance());

    public StarRobot(){}

    public IntakeMechanism getIntakeMechanism() {
        return intakeMechanism;
    }
    public TurretLimelightMechanism getTurretLimelightMechanism() {
        return turretLimelightMechanism;
    }


//    public void startDrive(Gamepad gamepad1) {
////        DriveCommands.mecanumDrive(
////                Drivetrain.frontLeft,
////                Drivetrain.frontRight,
////                Drivetrain.backLeft,
////                Drivetrain.backRight,
////                gamepad1
//////                () -> follower.getPose().getHeading() / -> for field centric
////        ).schedule();
//    }

    public Command init() {
        return parallel(
                intakeMechanism.initialize(),
                turretLimelightMechanism.initialize()
        );
    }

    @NonNull
    @Override
    public Set<Mechanism> getMechanisms() {
        return Set.of(intakeMechanism, turretLimelightMechanism /*drivetrain*/);
    }
}

