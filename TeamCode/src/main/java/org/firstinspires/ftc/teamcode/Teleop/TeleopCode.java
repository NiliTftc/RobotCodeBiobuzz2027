package org.firstinspires.ftc.teamcode.Teleop;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.Data.Alliance;
import org.firstinspires.ftc.teamcode.Data.FieldMap;
import org.firstinspires.ftc.teamcode.Data.RobotMap;
import org.firstinspires.ftc.teamcode.Data.StarRobot;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

//import org.firstinspires.ftc.teamcode.Mechanisms.IntakeMechanism;

@NextTeleop(name = "TeleopCode")
public class TeleopCode extends NextOpMode {


    CommandGamepad gp2 = new CommandGamepad(gamepad2);
    CommandGamepad gp1 = new CommandGamepad(gamepad1);

    double forward = -getGp1().leftStickY().getValue();
    double lateral = -getGp1().leftStickX().getValue();
    double turn = -getGp1().rightStickX().getValue();

    private Follower follower;
    Pose targetPose;
    Pose robotPose;
    public StarRobot starRobot;
    boolean hasMatchStarted = false;
    double headingOffset = 0;

    public TeleopCode(StarRobot starRobot) {
        super(starRobot, BulkReadHook.INSTANCE);
        this.starRobot = starRobot;
    }

    public CommandGamepad getGp1() {
        return gp1;
    }

    public CommandGamepad getGp2() {
        return gp2;
    }

    public Command resetIMU() {
        return instant(() ->
                headingOffset = robotPose.heading()
        );
    }

//    public Command FourBallShootPollenPIDF(double speed) {
//        return sequential(
//                starRobot.getShooterMechanism().ShootPIDF(speed),
//                waitUntil(() ->
//                        Math.abs(starRobot.getShooterMechanism().ShooterVel)
//                                >= Math.abs(speed) - 400
//                ),
//                starRobot.getIntakeMechanism().IntakePow(RobotMap.INTAKE_POWER),
//                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_OPEN)
//
//        );
//    }

//    public Command StopShooting(double speedStop) {
//        return sequential(
//                starRobot.getShooterMechanism().ShootPIDF(speedStop),
//                starRobot.getIntakeMechanism().IntakePow(0),
//                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_CLOSE)
//
//        );
//    }

        public Command FourBallShootPollen(double speed, double pos) {
        return sequential(
                starRobot.getShooterMechanism().Shoot(speed),
//                starRobot.getShooterMechanism().AnglePollenPos(pos),
                waitMs(2000),
                starRobot.getShooterMechanism().ServoLaunch(1),
                starRobot.getIntakeMechanism().IntakePow(RobotMap.INTAKE_POWER),
                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_OPEN)
        );
    }

    public Command StopShootPollen(double speedStop) {
        return parallel(
                starRobot.getShooterMechanism().Shoot(speedStop),
                starRobot.getShooterMechanism().ServoLaunch(0),
                starRobot.getIntakeMechanism().IntakePow(0),
                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_CLOSE)
        );
    }

    public Command IntakeFull(double pow) {
        return sequential(
                starRobot.getShooterMechanism().ServoLaunch(0),
                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_CLOSE),
                starRobot.getIntakeMechanism().IntakePow(pow)
        );
    }



    @Override
    public void disabledPeriodic(){
        follower = Constants.create(hardwareMap);
        starRobot.alliance = FieldMap.AUTO_ALLIANCE;
        if (FieldMap.AUTO_ALLIANCE == Alliance.RED) {
            targetPose = FieldMap.RED_SCORE;
        } else {
            targetPose = FieldMap.BLUE_SCORE;
        }
    }

    @Override
    public void start() {
        starRobot.init().schedule();
        hasMatchStarted = true;

        gp1.rightBumper().onTrue(resetIMU());

//        gp1.x().onTrue(
//                starRobot.getShooterMechanism().Shoot(0)
//        );
//
//        gp1.a().onTrue(
//                starRobot.getShooterMechanism().ServoLaunch(1)
//        );
//
//        gp1.b().onTrue(
//                starRobot.getIntakeMechanism().IntakePow(-1)
//        );
//
//        gp1.y().onTrue(
//                starRobot.getIntakeMechanism().IntakePow(0)
//        );

        gp2.a().onTrue(IntakeFull(-1));
//        gp2.a().onTrue(starRobot.getShooterMechanism().BlockerPollenPos(0));
//        gp2.b().onTrue(starRobot.getShooterMechanism().BlockerPollenPos(0.3));
        gp2.x().onTrue(IntakeFull(0));
        gp2.y().onTrue(IntakeFull(0.3));
        gp2.rightBumper().onTrue(FourBallShootPollen(0.75, 0));
        gp2.leftBumper().onTrue(StopShootPollen(0.2));
    }

    @Override
    public void periodic() {
        //DRIVE
        forward = -getGp1().leftStickY().getValue();
        lateral = -getGp1().leftStickX().getValue();
        turn = -getGp1().rightStickX().getValue();

        //ROBOT POSITION ON FIELD CORDS
        robotPose = follower.pose(); // returns a Pose object

        DrivePowers powers = ManualDrive.fieldCentric(
                forward,
                lateral,
                turn,
                robotPose.heading() - headingOffset
        );
        ManualDrive.driveOrHold(follower, powers);

        follower.update();

        //TURRET
//        starRobot.getTurretLimelightMechanism().turretAim(robotPose, targetPose);

        Telemetry.log("posX:  ", robotPose.x());
        Telemetry.log("posX:  ", robotPose.y());
        Telemetry.log("posX:  ", robotPose.heading());
        Telemetry.update();
    }
}