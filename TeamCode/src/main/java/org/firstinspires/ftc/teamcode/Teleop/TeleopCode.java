package org.firstinspires.ftc.teamcode.Teleop;

//import static org.firstinspires.ftc.teamcode.RobotData.Robot.NextRobot.INTAKE_MECHANISM;

//import static org.firstinspires.ftc.teamcode.RobotData.Robot.NextRobot.INTAKE_MECHANISM;


import org.firstinspires.ftc.teamcode.Data.StarRobot;
//import org.firstinspires.ftc.teamcode.Mechanisms.IntakeMechanism;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

@NextTeleop(name = "TeleopCode")
public class TeleopCode extends NextOpMode {

    boolean hasMatchStarted = false;
    public StarRobot starRobot;
    public TeleopCode(StarRobot starRobot) {
        super(starRobot, BulkReadHook.INSTANCE);
        this.starRobot = starRobot;
    }

    @Override
    public void start() {
        hasMatchStarted = true;
        starRobot.init().schedule();

        CommandGamepad gp1 = new CommandGamepad(gamepad1);
        CommandGamepad gp2 = new CommandGamepad(gamepad2);
//        starRobot.startDrive(gamepad1);
        gp2.b().onTrue(starRobot.getIntakeMechanism().RampIntake(1, 1));
        gp2.x().onTrue(starRobot.getIntakeMechanism().TransmitionIntake(1, 1));
        gp2.y().onTrue(starRobot.getIntakeMechanism().FullStop(0));



    }

    @Override
    public void periodic() {
        Telemetry.log("Status", "Running");
    }


}

