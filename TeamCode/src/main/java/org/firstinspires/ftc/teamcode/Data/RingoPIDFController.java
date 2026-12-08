package org.firstinspires.ftc.teamcode.Data;

public class RingoPIDFController {

    private double kp;
    private double ki;
    private double kd;
    private double kf;

    private double target;
    private double integral;
    private double previousError;

    private double integralLimit = 1000.0;

    public RingoPIDFController(double kp, double ki,
                              double kd, double kf) {

        this.kp = kp;
        this.ki = ki;
        this.kd = kd;
        this.kf = kf;

        this.target = 0.0;
        this.integral = 0.0;
        this.previousError = 0.0;
    }

    public void setTarget(double target) {
        this.target = target;
        this.integral = 0.0;
        this.previousError = 0.0;
    }

    public double getTarget() {
        return target;
    }

    public double getKp() {
        return kp;
    }

    public double getKi() {
        return ki;
    }

    public double getKd() {
        return kd;
    }

    public double getKf() {
        return kf;
    }

    public void setIntegralLimit(double limit) {
        this.integralLimit = Math.abs(limit);
    }

    public void reset() {
        integral = 0.0;
        previousError = 0.0;
    }

    public double calculateOutput(double currentValue,
                                  double deltaTime) {

        if (deltaTime <= 0.0 || target == 0.0) {
            reset();
            return 0.0;
        }

        double error = target - currentValue;

        // Proportional
        double proportionalTerm = kp * error;

        // Integral with anti-windup
        integral += error * deltaTime;

        integral = Math.max(-integralLimit,
                Math.min(integral, integralLimit));

        double integralTerm = ki * integral;

        // Derivative
        double derivativeTerm =
                kd * ((error - previousError) / deltaTime);

        // Feedforward
        double feedforwardTerm = kf * target;

        // PIDF output
        double output = proportionalTerm
                + integralTerm
                + derivativeTerm
                + feedforwardTerm;

        previousError = error;

        // Limit motor power
        return Math.max(-1.0, Math.min(1.0, output));
    }
}
