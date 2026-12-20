package org.firstinspires.ftc.teamcode.Autonomous;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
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


@Autonomous(name = "autoRedLowHiveShort", group = "Autonomous")
public class autoRedLowHiveShort extends LinearOpMode {

    private Follower follower;
    public StarRobot starRobot;

    public DcMotor shooter;
    public DcMotor intake;
    public CRServo servoLaunch;
    public Servo servoBlock;
    public Servo servoAim;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(59, 132, 270);
    private final Pose path1 = poseFactory.of(12, 120, 0);
    private final Pose path1Control1 = poseFactory.of(65.908, 101.1539, 0);

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                waitMs(15000),
                instant(()-> servoAim.setPosition(0.57)),
                instant(()-> shooter.setPower(0.67)),
                waitMs(1000),
                instant(()-> servoLaunch.setPower(1)),
                instant(()-> servoBlock.setPosition(0)),
                instant(()-> intake.setPower(1)),
                waitMs(5000),
                instant(()-> shooter.setPower(0)),
                instant(()-> servoBlock.setPosition(0.25)),
                instant(()-> intake.setPower(0)),
                follow(follower, path1()),
                waitMs(2000)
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
            telemetry.update();
        }
    }
}
