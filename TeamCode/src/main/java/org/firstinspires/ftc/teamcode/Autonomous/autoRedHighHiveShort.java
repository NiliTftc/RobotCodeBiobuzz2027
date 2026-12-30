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
import com.pedropathing.paths.interpolator.Interpolator;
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


@Autonomous(name = "autoRedHighHiveRobotMove", group = "Autonomous")
public class autoRedHighHiveShort extends LinearOpMode {

    private Follower follower;
    public StarRobot starRobot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 180);
    private final Pose path1 = poseFactory.of(8, 47, 180);
    private final Pose path1Control1 = poseFactory.of(40.5072, 51.3165, 0);
    private final Pose point2 = poseFactory.of(47, 128, 90);
    private final Pose point2Control1 = poseFactory.of(21.2569, 73.7033, 0);
    private final Pose point2Control2 = poseFactory.of(-10, 130, 0);
    private final Pose point2Control3 = poseFactory.of(15.7899, 12.0858, 0);
    private final Pose point2Segment1Start = poseFactory.of(47, 128, 180);
    private final Pose point2Segment1End = poseFactory.of(47, 128, 270);
    private final Pose point2Segment2Start = poseFactory.of(47, 128, 270);
    private final Pose point2Segment2End = poseFactory.of(47, 128, 90);
    private final Pose point3 = poseFactory.of(47, 134, 90);
    private final Pose point4Start = poseFactory.of(47, 134, 90);
    private final Pose point4 = poseFactory.of(12, 115, 0);
    private final Pose point4Control1 = poseFactory.of(43.2506, 115.8158, 0);

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(path1, point2Control1, point2Control2, point2Control3, point2).heading(Interpolator.piecewise().until(0.25, Interpolator.linear(point2Segment1Start, point2Segment1End)).until(1, Interpolator.linear(point2Segment2Start, point2Segment2End)));
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.curve(point4Start, point4Control1, point4).linear(point4Start, point4);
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
                //Blocker Open
                //Intake -> Blocker Close
                follow(follower, path1()),
                follow(follower, path2()),
                //Blocker Open
                follow(follower, path3()),
                //Intake and Launch, Blocker Open
                follow(follower, path4())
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
