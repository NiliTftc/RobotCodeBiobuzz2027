package org.firstinspires.ftc.teamcode.Autonomous;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Data.Alliance;
import org.firstinspires.ftc.teamcode.Data.FieldMap;
import org.firstinspires.ftc.teamcode.Data.RobotMap;
import org.firstinspires.ftc.teamcode.Data.StarRobot;
import org.firstinspires.ftc.teamcode.pedro.Constants;


//@Autonomous(name = "autoRedHighHive", group = "Autonomous")
public class autoRedHighHive extends LinearOpMode {

    private Follower follower;
    public StarRobot starRobot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(54, 8, 180);
    private final Pose path1 = poseFactory.of(12, 47, 180);
    private final Pose path1Control1 = poseFactory.of(40.5072, 51.3165, 0);
    private final Pose point2Start = poseFactory.of(12, 47, 180);
    private final Pose point2 = poseFactory.of(48, 117, 90);
    private final Pose point2Control1 = poseFactory.of(37.5043, 48.0029, 0);
    private final Pose point2Control2 = poseFactory.of(21.5986, 108.7955, 0);
    private final Pose point3 = poseFactory.of(48, 123, 90);
    private final Pose point4Start = poseFactory.of(48, 123, 90);
    private final Pose point4 = poseFactory.of(12, 95, 0);
    private final Pose point4Control1 = poseFactory.of(42.9552, 89.8208, 0);

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2Control2, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.curve(point4Start, point4Control1, point4).linear(point4Start, point4);
    }

    public Command FourBallShootPollen(double speed) {
        return sequential(
                starRobot.getShooterMechanism().Shoot(speed),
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

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                FourBallShootPollen(0.7),
//                waitMs(3000),// launch
                follow(follower, path1()),
                IntakeFull(-1),
                waitMs(2000),// intake
                follow(follower, path2()),
                waitMs(3000),// launch
                follow(follower, path3()),
                waitMs(2000),// intake
                waitMs(3000),// launch
                follow(follower, path4())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        FieldMap.AUTO_ALLIANCE = Alliance.RED;

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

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
    }
}
