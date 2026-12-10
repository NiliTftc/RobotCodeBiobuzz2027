package org.firstinspires.ftc.teamcode.TeleOp;

import com.pedropathing.ivy.Scheduler;

import org.firstinspires.ftc.teamcode.Data.Alliance;
import org.firstinspires.ftc.teamcode.Data.StarRobot;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;

@NextTeleop(name = "A TeleopLL red")
public class TeleopLLRed extends NextOpMode {

    public boolean hasMatchStarted = false;
    public Alliance alliance = Alliance.BLUE;

    public StarRobot starRobot;

    public TeleopLLRed(StarRobot starRobot) {
        super(starRobot, BulkReadHook.INSTANCE);
        this.starRobot = starRobot;

        Scheduler.reset();
    }


    @Override
    public void start() {
        starRobot.getLimeLightTurret().RSTtimer();
        starRobot.getLimeLightTurret().periodic();
        starRobot.getLimeLightTurret().ResetEncoder();
        starRobot.init();


        hasMatchStarted = true;
//        starRobot.init().schedule();

//        CommandGamepad gp1 = new CommandGamepad(gamepad1);
//        starRobot.startDrive(gamepad1);

    }

    @Override
    public void periodic() {
        if (hasMatchStarted) {
            starRobot.getLimeLightTurret().moveDegrees();
            Telemetry.log("matchStarted");
        }
    }

    @Override
    public void end() {

    }
}