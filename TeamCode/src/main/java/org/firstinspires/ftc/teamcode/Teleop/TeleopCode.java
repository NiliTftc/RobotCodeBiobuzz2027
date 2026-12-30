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
import org.firstinspires.ftc.teamcode.Data.RingoPIDController;
import org.firstinspires.ftc.teamcode.Data.RobotMap;
import org.firstinspires.ftc.teamcode.Data.StarRobot;
import org.firstinspires.ftc.teamcode.Mechanisms.TurretLimelightMechanism;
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
    double shooterSpeed = 0.65;
    double distance;
    double ServoCurrentPos;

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

//    public Command resetTurret() {
//        return instant(() ->
//                RobotMap.TURRET_OFFSET = (RobotMap.TURRET_CURRENT_POS * RobotMap.TURRET_GEAR_RATIO)
//        );
//    }

    public Command AddShootSpeed() {
        return instant(() ->
                shooterSpeed = shooterSpeed + 0.025
        );
    }

    public Command SubShootSpeed() {
        return instant(() ->
                shooterSpeed = shooterSpeed - 0.025
        );
    }

    public Command ResetShootSpeed() {
        return instant(() ->
                shooterSpeed = 0.65
        );
    }

    public Command FourBallShootPollenPIDF(double speed) {
        return sequential(
                starRobot.getShooterMechanism().AnglePollenPos(ServoCurrentPos),
                starRobot.getShooterMechanism().ShootPIDF(speed)
//                waitMs(2000),
//                starRobot.getIntakeMechanism().IntakePow(RobotMap.INTAKE_POWER),
//                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_OPEN)

        );
    }

    public Command StopShootingPIDF(double speedStop) {
        return sequential(
                starRobot.getShooterMechanism().ShootPIDF(speedStop),
                starRobot.getIntakeMechanism().IntakePow(0),
                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_CLOSE)

        );
    }

//        public Command FourBallShootPollen(double pos) {
//        return sequential(
//                instant(() ->
//                        starRobot.getShooterMechanism().Shoot(shooterSpeed).schedule()
//                ),
//                starRobot.getShooterMechanism().AnglePollenPos(pos),
//                waitMs(2000),
//                starRobot.getShooterMechanism().ServoLaunch(1),
//                starRobot.getIntakeMechanism().IntakePow(RobotMap.INTAKE_POWER),
//                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_OPEN)
//        );
//    }
//
//    public Command StopShootPollen(double speedStop) {
//        return parallel(
//                starRobot.getShooterMechanism().Shoot(speedStop),
//                starRobot.getShooterMechanism().ServoLaunch(0),
//                starRobot.getIntakeMechanism().IntakePow(0),
//                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_CLOSE)
//        );
//    }



    public Command IntakeFull(double pow) {
        return sequential(
                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_CLOSE),
                starRobot.getShooterMechanism().ServoLaunch(0.5),
                starRobot.getIntakeMechanism().IntakePow(pow)
        );
    }

    public Command IntakeReverse(double pow) {
        return sequential(
                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_CLOSE),
                starRobot.getShooterMechanism().ServoLaunch(-1),
                starRobot.getIntakeMechanism().IntakePow(pow)
        );
    }

    public Command IntakeStop() {
        return sequential(
                starRobot.getShooterMechanism().BlockerPollenPos(RobotMap.BLOCKER_POS_CLOSE),
                starRobot.getShooterMechanism().ServoLaunch(0),
                starRobot.getIntakeMechanism().IntakePow(0)
        );
    }

    @Override
    public void disabledPeriodic(){
        Telemetry.log("INIT", "disabledPeriodic running");
        Telemetry.log("getAngle:  ", starRobot.getTurretLimelightMechanism().getAngle());
//        Telemetry.update();
        follower = Constants.create(hardwareMap);
        starRobot.alliance = FieldMap.AUTO_ALLIANCE;
        if (FieldMap.AUTO_ALLIANCE == Alliance.RED) {
            targetPose = FieldMap.RED_SCORE;
        } else {
            targetPose = FieldMap.BLUE_SCORE;
        }
        starRobot.init().schedule();
        starRobot.updateMechanisms();
        gp1.x().onTrue(starRobot.getTurretLimelightMechanism().ResetEncoder());
        resetIMU();
    }



    @Override
    public void start() {
        hasMatchStarted = true;
        starRobot.getTurretLimelightMechanism().ResetEncoder();
        gp1.x().onTrue(starRobot.getTurretLimelightMechanism().ResetEncoder());
//
//        gp1.a().onTrue(
//                resetIMU()
//        );
//        gp2.a().onTrue(starRobot.getShooterMechanism().BlockerPollenPos(0));
//        gp2.b().onTrue(starRobot.getShooterMechanism().BlockerPollenPos(0.3));
//        gp1.y().onTrue(
//                starRobot.getShooterMechanism().AnglePollenPos(0)
//        );



        gp1.rightBumper().onTrue(
                AddShootSpeed()
        );

        gp1.leftBumper().onTrue(
                SubShootSpeed()
        );

        gp1.a().onTrue(
                resetIMU()
        );

        gp1.b().onTrue(
                ResetShootSpeed()
        );

        gp2.a().onTrue(IntakeFull(RobotMap.INTAKE_POWER));
        gp2.x().onTrue(IntakeStop());
        gp2.y().onTrue(IntakeReverse(RobotMap.INTAKE_REVERSE_POWER));
        gp2.rightBumper().onTrue(FourBallShootPollenPIDF(RobotMap.SHOOTER_SPEED));
        gp2.leftBumper().onTrue(StopShootingPIDF(RobotMap.SHOOTER_SPEED_STOP));

        gp1.x().onTrue(starRobot.getIntakeMechanism().RampServosMove(0));
        gp1.y().onTrue(starRobot.getIntakeMechanism().RampServosMove(0.4));
    }

    @Override
    public void periodic() {
        //DRIVE
        forward = -getGp1().leftStickY().getValue();
        lateral = -getGp1().leftStickX().getValue();
        turn = -getGp1().rightStickX().getValue();

        //ROBOT POSITION ON FIELD CORDS
        robotPose = follower.pose();

        DrivePowers powers = ManualDrive.fieldCentric(
                forward,
                lateral,
                turn,
                robotPose.heading() - headingOffset
        );
        ManualDrive.driveOrHold(follower, powers);

        follower.update();

        //TURRET
        starRobot.getTurretLimelightMechanism().turretAim(robotPose, targetPose);

        //SERVO AUTO MOVE
        distance = robotPose.distance(targetPose);
        starRobot.getShooterMechanism().ServoAutoMove(distance);
        ServoCurrentPos = starRobot.getShooterMechanism().getServoCurrPos();

        Telemetry.log("ShooterSpeed:  ", shooterSpeed);
        Telemetry.log("robotPoseX:  ", robotPose.x());
        Telemetry.log("robotPoseY:  ", robotPose.y());
        Telemetry.log("robotPoseH:  ", robotPose.heading());

        Telemetry.log("newTurretTarget:  ", starRobot.getTurretLimelightMechanism().getPID().getTarget());
        Telemetry.log("getAngle:  ", starRobot.getTurretLimelightMechanism().getAngle());
        Telemetry.log("runtime:  ", starRobot.getTurretLimelightMechanism().getDeltaTime());
        Telemetry.log("safePower:  ", starRobot.getTurretLimelightMechanism().getSafePower());
        Telemetry.update();

    }
}