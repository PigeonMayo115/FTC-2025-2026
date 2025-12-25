package org.firstinspires.ftc.teamcode.utils;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.util.Range;

/*
This class is a util class that adds the ability for a robot to heading-lock onto
apriltags using le Limelight (3a) and its tx value

I also added the ability to change these values in panels o.o

TO USE:

Init: private LimelightApriltagHeadingLock [NAME]  = new LimelightApriltagHeadingLock();

Loop:

double turn = gamepad1.right_stick_x;
double driveY = leftStickY;
double driveX = leftStickX;

if (gamepad1.a && result.isValid()) { // I used A to trigger the lock
    turn += [NAME].update(result.getTx()); // Need to fetch apriltag Tx value, llresult named result
} else {
    tagLock.reset();
}

double d = Math.max(Math.abs(driveY) + Math.abs(driveX) + Math.abs(turn), 1);
drive(driveY, driveX, turn, d, leftBump);

Drive Method:
public void drive(double leftY, double leftX, double rightX, double d, boolean leftBump) {
        // Calculate motor power
        double lfp = leftY + leftX + rightX / d;
        double rfp = leftY - leftX - rightX / d;
        double lbp = leftY - leftX + rightX / d;
        double rbp = leftY + leftX - rightX / d;

        double powerReductionFactor = 1;
        if (leftBump) {
            powerReductionFactor = 0.5;
        }

        leftFront.setPower(powerReductionFactor*lfp);
        rightFront.setPower(powerReductionFactor*rfp);
        leftBack.setPower(powerReductionFactor*lbp);
        rightBack.setPower(powerReductionFactor*rbp);
    }
*/

@Configurable
public class LimelightApriltagHeadingLock {
    // Config - change these!
    public static double kP = 2; // Proportional gain - converts degrees of error to turning power (Slows rotation as you approach center)
    public static double kD = 0.1; // Derivative gain - measures how fast the error is changing
    public static double deadbandDeg = 0.6; // Kinda like a "don't care" area - ignores tiny errors near center of tag
    public static double alpha = 999; // Smoothing factor - trust X% of the data (1 = snappy 0 = laggggg)
    public static double maxTurn = 1; // Max turning power

    /*
    kP = how hard to turn
    alpha = how fast we react
    kD = how softly we stop
    deadband = how quiet we stay
    maxTurn = how much power we're allowed
     */

    // Don't touch these
    private double filteredTx = 0.0; // Low-pass filtered version of the Tx
    private double lastError = 0.0;

    public double update(double rawTx) {

        // Low-pass filter the Tx using alpha
        filteredTx += alpha * (rawTx - filteredTx);

        // Deadband
        if (Math.abs(filteredTx) < deadbandDeg) { // If within dead zone/idc zone
            filteredTx = 0; // set the offset to 0 (pretend like we're perfectly aligned)
        }

        // PD control
        double turn = (filteredTx * kP) + ((filteredTx - lastError) * kD);

        // clip turning amount if it is outside of the specified maxes
        // Range.clip(numberToClip, Min, Max);
        turn = Range.clip(turn, -maxTurn, maxTurn);

        lastError = filteredTx; // Debug but put the amount of error on display
        return turn;
    }

    public void reset() {
        filteredTx = 0.0; // Woah we're perfectly aligned trust
        lastError = 0.0; // Debug
    }

    // Debug functions
    public double getFilteredTx() {
        return filteredTx;
    }
    public double getLastError() {
        return lastError;
    }
}
