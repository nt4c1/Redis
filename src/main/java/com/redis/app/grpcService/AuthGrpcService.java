package com.redis.app.grpcService;

import com.redis.app.proto.*;
import com.redis.app.service.OtpService;
import io.grpc.stub.StreamObserver;
import io.micronaut.grpc.annotation.GrpcService;
import jakarta.inject.Inject;

@GrpcService
public class AuthGrpcService extends AuthServiceGrpc.AuthServiceImplBase {

    @Inject
    OtpService otpService;


    @Override
    public void sendOtp(OtpRequest request,
                        StreamObserver<OtpResponse1> responseStreamObserver){
        String userId = request.getUserId();
        String otp = otpService.generate(userId);

        OtpResponse1 resp = OtpResponse1.newBuilder()
                .setMessage("Otp Generated Successfully!")
                .setOtp(otp).build();
        responseStreamObserver.onNext(resp);
        responseStreamObserver.onCompleted();
    }

    @Override
    public void verifyOtp(VerifyOtpRequest req,
                          StreamObserver<OtpResponse> obs) {

        boolean success =
                otpService.verify(req.getUserId(), req.getOtp());

        obs.onNext(OtpResponse.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "Verified" : "Invalid OTP")
                .build());
        obs.onCompleted();
    }
}
