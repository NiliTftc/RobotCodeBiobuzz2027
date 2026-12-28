package org.firstinspires.ftc.teamcode.Autonomous;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Data.Alliance;
import org.firstinspires.ftc.teamcode.Data.FieldMap;
import org.firstinspires.ftc.teamcode.Data.RobotMap;
import org.firstinspires.ftc.teamcode.Data.StarRobot;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.Set;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.opmode.BulkReadHook;


@Autonomous(name = "autoRedHighHiveShort", group = "Autonomous")
public class autoRedHighHiveShort extends LinearOpMode {

    private Follower follower;
    public StarRobot starRobot;

    public DcMotor shooter;
    public DcMotor intake;
    public CRServo servoLaunch;
    public Servo servoBlock;
    public Servo servoAim;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55, 8, 90);
    private final Pose path1 = poseFactory.of(10, 95, 0);

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Command FourBallShootPollenPIDF(double speed) {
        return sequential(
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

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                FourBallShootPollenPIDF(800)
        );
    }




    @Override
    public void runOpMode() {
        Scheduler.reset();
        starRobot = new StarRobot();
        schedule(starRobot.init());
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        FieldMap.AUTO_ALLIANCE = Alliance.RED;

        shooter = hardwareMap.get(DcMotorEx.class, "1C");
        intake = hardwareMap.get(DcMotorEx.class, "0C");
        servoLaunch = hardwareMap.get(CRServo.class, "01C");
        servoBlock = hardwareMap.get(Servo.class, "04C");
        servoAim = hardwareMap.get(Servo.class, "03C");
        servoLaunch.setDirection(DcMotorSimple.Direction.REVERSE);

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            starRobot.updateMechanisms();
            Scheduler.execute();

            NextMotor.Companion.getMotorEventLoop().poll();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            FieldMap.END_AUTO_POS = follower.pose();
            telemetry.update();
        }
        NextMotor.Companion.getMotorEventLoop().clear();
    }
}
