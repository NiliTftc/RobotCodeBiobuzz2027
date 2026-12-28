package org.firstinspires.ftc.teamcode.Data;

import static com.pedropathing.ivy.groups.Groups.parallel;

import androidx.annotation.NonNull;

import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Gamepad;

//import org.firstinspires.ftc.teamcode.Mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.Mechanisms.CheckMotorM;
import org.firstinspires.ftc.teamcode.Mechanisms.IntakeMechanism;
import org.firstinspires.ftc.teamcode.Mechanisms.ShooterMechanism;
import org.firstinspires.ftc.teamcode.Mechanisms.TurretLimelightMechanism;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.drive.DriveCommands;

public class StarRobot implements NextRobot {
    public Alliance alliance = FieldMap.AUTO_ALLIANCE;
    public Alliance getAlliance() {
        return alliance;
    }

    public final ShooterMechanism shooterMechanism = new ShooterMechanism();

    public final IntakeMechanism intakeMechanism = new IntakeMechanism();
    public final CheckMotorM checkMotorM = new CheckMotorM();
    public final TurretLimelightMechanism turretLimelightMechanism = new TurretLimelightMechanism(getAlliance());

    public StarRobot(){}

    public IntakeMechanism getIntakeMechanism() {
        return intakeMechanism;
    }

    public CheckMotorM getCheckMotorM() { return checkMotorM; }

    public ShooterMechanism getShooterMechanism() {
        return shooterMechanism;
    }
    public TurretLimelightMechanism getTurretLimelightMechanism() {
        return turretLimelightMechanism;
    }
    public Command init() {
        return parallel(
                intakeMechanism.initialize(),
                shooterMechanism.initialize(),
                turretLimelightMechanism.initialize()
        );
    }

    public void updateMechanisms() {

        periodic();

        for (Mechanism mechanism : getMechanisms()) {
            mechanism.periodic();
        }
    }

    @NonNull
    @Override
    public Set<Mechanism> getMechanisms() {
        return Set.of(shooterMechanism, intakeMechanism, checkMotorM, turretLimelightMechanism /*drivetrain*/);
    }
}

