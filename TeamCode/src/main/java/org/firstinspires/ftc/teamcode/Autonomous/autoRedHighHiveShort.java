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

import org.firstinspires.ftc.teamcode.Data.Alliance;
import org.firstinspires.ftc.teamcode.Data.FieldMap;
import org.firstinspires.ftc.teamcode.Data.RobotMap;
import org.firstinspires.ftc.teamcode.Data.StarRobot;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import dev.nextftc.robot.opmode.BulkReadHook;


@Autonomous(name = "autoRedHighHiveShort", group = "Autonomous")
public class autoRedHighHiveShort extends LinearOpMode {

    private Follower follower;
    public StarRobot starRobot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55, 8, 90);
    private final Pose path1 = poseFactory.of(10, 95, 0);

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Command FourBallShootPollen(double speed) {
        return sequential(
                starRobot.getShooterMechanism().Shoot(speed),
                waitMs(2000),
                starRobot.getShooterMechanism().ServoLaunch(1),
                starRobot.getIntakeMechanism().IntakePow(-1),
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
                instant(()-> starRobot.getShooterMechanism().ShooterPollen.setThrottle(1)),
                waitMs(7000),// launch
//                StopShootPollen(0.2),
                follow(follower, path1()),
                waitMs(20_000)// extra
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        starRobot = new StarRobot();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        FieldMap.AUTO_ALLIANCE = Alliance.RED;

        waitForStart();
        schedule(sequential(
                starRobot.init(),
                autoRoutine()
        ));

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
