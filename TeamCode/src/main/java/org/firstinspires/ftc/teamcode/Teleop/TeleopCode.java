package org.firstinspires.ftc.teamcode.Teleop;

//import static org.firstinspires.ftc.teamcode.RobotData.Robot.NextRobot.INTAKE_MECHANISM;

//import static org.firstinspires.ftc.teamcode.RobotData.Robot.NextRobot.INTAKE_MECHANISM;


import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.Data.Alliance;
import org.firstinspires.ftc.teamcode.Data.FieldMap;
import org.firstinspires.ftc.teamcode.Data.RobotMap;
import org.firstinspires.ftc.teamcode.Data.StarRobot;
import org.firstinspires.ftc.teamcode.pedro.Constants;
//import org.firstinspires.ftc.teamcode.Mechanisms.IntakeMechanism;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

@NextTeleop(name = "TeleopCode")
public class TeleopCode extends NextOpMode {

    double forward = -gamepad1.left_stick_y;
    double lateral = gamepad1.left_stick_x;
    double turn = gamepad1.right_stick_x;
    private Follower follower;
    Pose targetPose;
    Pose robotPose;

    boolean hasMatchStarted = false;
    public StarRobot starRobot;
    public TeleopCode(StarRobot starRobot) {
        super(starRobot, BulkReadHook.INSTANCE);
        this.starRobot = starRobot;
    }


    @Override
    public void disabledPeriodic(){
//        follower = Constants.create(hardwareMap);
//        starRobot.alliance = FieldMap.AUTO_ALLIANCE;
        if (FieldMap.AUTO_ALLIANCE == Alliance.RED) {
            targetPose = FieldMap.RED_SCORE;
        } else {
            targetPose = FieldMap.BLUE_SCORE;

        }
    }

    @Override
    public void start() {
        CommandGamepad gp1 = new CommandGamepad(gamepad1);
        CommandGamepad gp2 = new CommandGamepad(gamepad2);
        starRobot.getShooterMechanism().Shoot(0);

        hasMatchStarted = true;
        starRobot.init().schedule();


//        starRobot.startDrive(gamepad1);
//        gp2.b().onTrue(starRobot.getIntakeMechanism().RampIntake(1, 1));
//        gp2.x().onTrue(starRobot.getIntakeMechanism().TransmitionIntake(1, 0.8));
//        gp2.rightBumper().onTrue(starRobot.getIntakeMechanism().IntakePow(0.7));
//        gp2.leftBumper().onTrue(starRobot.getIntakeMechanism().IntakePow(0.9));
//        gp2.y().onTrue(starRobot.getIntakeMechanism().FullStop(0));

        gp2.dpadUp().onTrue(starRobot.getShooterMechanism().Shoot(RobotMap.SHOOTER_SPEED));
        gp2.dpadRight().onTrue(starRobot.getShooterMechanism().Shoot(RobotMap.SHOOTER_SPEED_STOP));
        gp2.dpadDown().onTrue(starRobot.getShooterMechanism().Shoot(0));
    }

    @Override
    public void periodic() {
        //DRIVE
        forward = -gamepad1.left_stick_y;
        lateral = gamepad1.left_stick_x;
        turn = gamepad1.right_stick_x;

//        DrivePowers powers = ManualDrive.fieldCentric(
//                forward,
//                lateral,
//                turn,
//                follower.pose().heading()
//        );
//        ManualDrive.driveOrHold(follower, powers);

//        follower.update();

        //TURRET
//        starRobot.getTurretLimelightMechanism().turretAim(robotPose, targetPose);

        //ROBOT POSITION ON FIELD CORDS
//        robotPose = follower.pose(); // returns a Pose object
    }

    @Override
    public void end() {
        starRobot.getShooterMechanism().Shoot(0);
    }
}

