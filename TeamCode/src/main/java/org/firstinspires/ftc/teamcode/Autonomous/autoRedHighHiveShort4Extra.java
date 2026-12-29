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
import org.firstinspires.ftc.teamcode.Data.StarRobot;
import org.firstinspires.ftc.teamcode.pedro.Constants;


@Autonomous(name = "autoRedHighHiveShort4Extra", group = "Autonomous")
public class autoRedHighHiveShort4Extra extends LinearOpMode {

    private Follower follower;
    public StarRobot starRobot;

    public DcMotor shooter;
    public DcMotor intake;
    public CRServo servoLaunch;
    public Servo servoBlock;
    public Servo servoAim;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 9, 90);
    private final Pose path1 = poseFactory.of(6, 14, -90);
    private final Pose path1Control1 = poseFactory.of(14.31, 65.9795, 0);
    private final Pose path1Segment1Start = poseFactory.of(6, 14, 90);
    private final Pose path1Segment1End = poseFactory.of(6, 14, 270);
    private final Pose path1Segment2Heading = poseFactory.of(6, 14, 270);
    private final Pose point2Start = poseFactory.of(6, 14, 270);
    private final Pose point2 = poseFactory.of(9, 95, 0);
    private final Pose point2Control1 = poseFactory.of(47.0622, 59.321, 0);

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).heading(Interpolator.piecewise().until(0.7, Interpolator.linear(path1Segment1Start, path1Segment1End)).until(1, Interpolator.constant(path1Segment2Heading)));
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                starRobot.getTurretLimelightMechanism().ResetEncoder(),
                waitMs(20_000),
                instant(()-> servoAim.setPosition(0.57)),
                instant(()-> shooter.setPower(0.65)),
                waitMs(1000),
                instant(()-> servoLaunch.setPower(1)),
                instant(()-> servoBlock.setPosition(0)),
                instant(()-> intake.setPower(1)),
                waitMs(5000),
                instant(()-> shooter.setPower(0)),
                instant(()-> servoBlock.setPosition(0.25)),
                instant(()-> intake.setPower(1)),
                follow(follower, path1()),
                waitMs(2000),
                instant(()-> intake.setPower(0)),
                follow(follower, path2()),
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
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            FieldMap.END_AUTO_POS = follower.pose();
            starRobot.getTurretLimelightMechanism().ResetEncoder();
            telemetry.update();
        }
    }
}
