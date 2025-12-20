package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.bylazar.configurables.annotations.Configurable;


import org.firstinspires.ftc.teamcode.custom.CheeksKicker;
import org.firstinspires.ftc.teamcode.custom.Shooterv2;
import org.firstinspires.ftc.teamcode.custom.TagType;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.custom.AprilTag;
import org.firstinspires.ftc.teamcode.custom.Intake;
import org.firstinspires.ftc.teamcode.custom.Loader;

@Autonomous
@Configurable
public class RedFarAuto extends OpMode {
    private Character leftBall = 'P';
    private Character midBall = 'G';
    private Character rightBall = 'P';
    private char[] order;
    private String motif = "PGP";
    public String autoStatus = "";
    public String shooterStatus = "";
    public String queryStatus = "";
    private boolean doneShooting = false;
    private boolean doneDecidingArm = false;
    private AprilTag april;
    private Follower follower;
    private CheeksKicker cheeks;
    private Shooterv2 shooter;
    private Intake intake;
    private Loader loader;
    private Timer pathTimer, actionTimer, opmodeTimer;
    ElapsedTime time = null;
    public static double flywheelSpeed = 1550;

    private int pathStep; // Which path we're on - this will start at zero (score preloaded balls) then go to one once we go to the next set

    private final Pose startPose = new Pose(88, 8, Math.toRadians(90)); // Start Pose - Bot at the corner of the red goal with it facing out into the field (feeder against the wall)
    private final Pose scoringPose = new Pose(88, 15, Math.toRadians(68)); // Scoring pose - red goal

    private Path move;
    private PathChain moveStart;

    public void buildPaths() {
        autoStatus = "Building paths...";
        move = new Path(new BezierLine(startPose, scoringPose)); // Make a path from starting pose to motif pose
        move.setLinearHeadingInterpolation(startPose.getHeading(), scoringPose.getHeading()); // Make the path also change our heading
    }

    public void autonomousPathUpdate() {
        switch(pathStep) { // If we're on step _ were going to do this (Main nav + shooting loop basically)
            // This will increment by 5 so more can be added later
            case -1:
                autoStatus = "Auto finished";
                break;

            case 1: // Navigate to motif pose
                if(!follower.isBusy()) {
                    autoStatus = "[nav] Movin";
                    follower.followPath(move);
                    setPathState(20);
                }
            case 20: // querry shooting order and pharse info
                autoStatus = "[qry] Fetching shooting order";
                order = query(motif, leftBall, midBall, rightBall);
                setPathState(25);
                break;

            case 25: // start shooting process (set flywheel velocity, set arms, etc)
                autoStatus = "[shoot] Starting shooting process";
                shooter.spinUp();
                shooter.spinUp(flywheelSpeed);
                cheeks.kickerRetract();
                cheeks.leftUp();
                cheeks.rightUp();
                if (pathTimer.getElapsedTime() > 1000) {
                    setPathState(30);
                }
                break;

            case 30: // Shoot ball 1
                autoStatus = "[shoot] Shooting first ball";
                doneShooting = shooter.shootBall(); // shooter manages its own internal states
                if (doneShooting) {
                    doneShooting = false;
                    midBall = ' ';    // mark middle ball fired
                    setPathState(35);
                }
                break;

            case 35: // Shoot ball 2
                autoStatus = "[sort] Picking second ball arm";
                if(!doneDecidingArm) {
                    if (order[1] == leftBall) {
                        cheeks.leftDown();
                        leftBall = ' ';
                        doneDecidingArm = true;
                        shooterStatus = "[sort] Picked left arm";
                    } else if (order[1] == rightBall) {
                        cheeks.rightDown();
                        rightBall = ' ';
                        doneDecidingArm = true;
                        shooterStatus = "[sort] Picked right arm";
                    } else { // reserve to left if ambiguous
                        cheeks.leftDown();
                        leftBall = ' ';
                        doneDecidingArm = true;
                        shooterStatus = "[sort] Picked left arm (reserve)";
                    }
                }

                // wait 1 second after deploying cheek before actually firing
                if (pathTimer.getElapsedTime() > 1000) {
                    doneDecidingArm = false;
                    setPathState(36);
                }
                break;

            case 36:
                // Fire second ball
                autoStatus = "[shoot] Shooting second ball";
                doneShooting = shooter.shootBall();
                if (doneShooting) {
                    doneShooting = false;
                    setPathState(40);
                }
                break;

            case 40: // Fire third ball
                autoStatus = "[sort] Picking third ball arm";
                if(!doneDecidingArm) {
                    if (order[2] == leftBall && leftBall != ' ') {
                        cheeks.leftDown();
                        leftBall = ' ';
                        doneDecidingArm = true;
                        shooterStatus = "[sort] Picked left arm";
                    } else if (order[2] == rightBall && rightBall != ' ') {
                        cheeks.rightDown();
                        rightBall = ' ';
                        doneDecidingArm = true;
                        shooterStatus = "[sort] Picked right arm";
                    } else if (rightBall != ' ') {
                        cheeks.rightDown();
                        rightBall = ' ';
                        doneDecidingArm = true;
                        shooterStatus = "[sort] Picked right arm (reserve)";
                    } else {
                        cheeks.leftDown();
                        leftBall = ' ';
                        doneDecidingArm = true;
                        shooterStatus = "[sort] Picked left arm (reserve)";
                    }
                }

                // wait 1 second after deploying cheek before firing
                if (pathTimer.getElapsedTime() > 1000) {
                    doneDecidingArm = false;
                    setPathState(41);
                }
                break;

            case 41:
                autoStatus = "[shoot] Shooting third ball";
                doneShooting = shooter.shootBall();
                if (doneShooting) {
                    doneShooting = false;
                    setPathState(-1);
                }
                break;
        }
    }

    public static char[] query(String motif, char armLeft, char active, char armRight) {
        /*
        This method takes in the motif pattern and the balls in the left, right, and middle chambers
        of the bot, and returns the optimal shooting pattern if we want the highest chance of
        satisfying the pattern.
        */
        char[] pattern = motif.toCharArray();

        char leftBall = Character.toUpperCase(armLeft);
        char midBall  = Character.toUpperCase(active);
        char rightBall = Character.toUpperCase(armRight);

        char[] order = new char[3]; // Order is a array of three characters
        order[0] = midBall; // First ball in the order is the ball in the middle

        boolean firstMotif = (pattern[0] == midBall); // is the middle ball the first on the motif?
        // Set next ball based on if the first motif was satisfied
        char next = firstMotif ? pattern[1] : pattern[0];

        if (leftBall == next) {
            order[1] = leftBall; // Next ball is left ball
            leftBall = ' ';
        } else if (rightBall == next) {
            order[1] = rightBall; // Next ball is right ball
            rightBall = ' ';
        } else {
            order[1] = leftBall; // Next ball is left ball [Reserve]
            leftBall = ' ';
        }

        if (leftBall != ' ') { // If we used the left ball, set it as next in order
            order[2] = leftBall;
            leftBall = ' ';
        } else if (rightBall != ' ') { // If we used the right ball, set it as next in order
            order[2] = rightBall;
            rightBall = ' ';
        } else {
            order[2] = 'P';
            // This should never happen but...?
        }

        return order; // Return final order array
    }

    public void setPathState(int pState) { // Updates path state and resets path timer
        pathStep = pState;
        pathTimer.resetTimer();
    }

    @Override
    public void init() {
        pathTimer = new Timer();
        opmodeTimer = new Timer();
        opmodeTimer.resetTimer();
        time = new ElapsedTime();

        shooter = new Shooterv2(hardwareMap);
        cheeks = new CheeksKicker(hardwareMap, time);
        april = new AprilTag(hardwareMap);
        intake = new Intake(hardwareMap, time);
        loader = new Loader(hardwareMap);

        follower = Constants.createFollower(hardwareMap);
        buildPaths();
        follower.setStartingPose(startPose);
    }

    @Override
    public void start() {
        cheeks.leftUp();
        cheeks.rightUp();
        opmodeTimer.resetTimer();
        setPathState(1);
    }

    @Override
    public void loop() {
        // These loop the movements of the robot, these must be called continuously in order to work
        follower.update(); // Updates pedro's understanding of the bot
        autonomousPathUpdate(); // Main state machine

        // Telemetry to Driver Hub for debugging
        telemetry.addData("Path Step", pathStep);
        telemetry.addData("Bot X", follower.getPose().getX());
        telemetry.addData("Bot Y", follower.getPose().getY());
        telemetry.addData("Bot Heading", follower.getPose().getHeading());
//        telemetry.addData("Loaded Balls L/M/R", "%c, %c, %c", leftBall, midBall, rightBall);
//        telemetry.addData("Motif", motif);
        telemetry.addLine();
        telemetry.addData("Auto Status", autoStatus);
        telemetry.addData("Shooter Status", shooterStatus + ", - Step: " + shooter.getStep());
        telemetry.addData("Query Status", queryStatus);
        telemetry.addData("Servo Debug - Kicker", cheeks.kicker.getPosition());
        telemetry.addData("Servo Debug - Left Arm", cheeks.leftCheek.getPosition());
        telemetry.addData("Servo Debug - Right Arm", cheeks.rightCheek.getPosition());
        telemetry.addData("Distance Debug - Middle", loader.getDistance());
        telemetry.addData("Balls Loader L/M/R", "%c, %c, %c", loader.left, loader.middle, loader.right);
        telemetry.addData("Loader ball detected", loader.ballPreviouslyDetected);
        telemetry.update();
    }
}
