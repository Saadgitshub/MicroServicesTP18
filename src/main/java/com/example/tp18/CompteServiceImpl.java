package com.example.tp18;

import com.example.tp18.entities.*;
import com.example.tp18.entities.TypeCompte;
import io.grpc.stub.StreamObserver;
import com.example.tp18.stubs.*;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

@GrpcService
public class CompteServiceImpl extends CompteServiceGrpc.CompteServiceImplBase {

    @Autowired
    private com.example.tp18.services.CompteService compteService;

    @Override
    public void allComptes(GetAllComptesRequest request, StreamObserver<GetAllComptesResponse> responseObserver) {
        Listm.example.tp18.entities.Compte> comptes = compteService.findAllComptes();
        
        List<Compte> grpcComptes = comptes.stream()
            .map(this::convertToGrpcCompte)
            .collect(Collectors.toList());
        
        GetAllComptesResponse response = GetAllComptesResponse.newBuilder()
            .addAllComptes(grpcComptes)
            .build();
        
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void compteById(GetCompteByIdRequest request, StreamObserver<GetCompteByIdResponse> responseObserver) {
        com.example.tp18.entities.Compte compte = compteService.findCompteById(request.getId());

        if (compte != null) {
            GetCompteByIdResponse response = GetCompteByIdResponse.newBuilder()
                    .setCompte(convertToGrpcCompte(compte))
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(new Throwable("Compte non trouvé avec l'ID: " + request.getId()));
        }
    }

    @Override
    public void totalSolde(GetTotalSoldeRequest request, StreamObserver<GetTotalSoldeResponse> responseObserver) {
        Listm.example.tp18.entities.Compte> comptes = compteService.findAllComptes();
        
        int count = comptes.size();
        float sum = (float) comptes.stream().mapToDouble(c -> c.getSolde()).sum();
        float average = count > 0 ? sum / count : 0;
        
        SoldeStats stats = SoldeStats.newBuilder()
            .setCount(count)
            .setSum(sum)
            .setAverage(average)
            .build();
        
        GetTotalSoldeResponse response = GetTotalSoldeResponse.newBuilder()
            .setStats(stats)
            .build();
        
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void saveCompte(SaveCompteRequest request, StreamObserver<SaveCompteResponse> responseObserver) {
        CompteRequest compteReq = request.getCompte();

        com.example.tp18.entities.Compte compte = new com.example.tp18.entities.Compte();
        compte.setSolde(compteReq.getSolde());
        compte.setDateCreation(compteReq.getDateCreation());
        compte.setType(compteReq.getType() == com.example.tp18.stubs.TypeCompte.COURANT
                ? TypeCompte.COURANT
                : TypeCompte.EPARGNE);

        com.example.tp18.entities.Compte savedCompte = compteService.saveCompte(compte);

        SaveCompteResponse response = SaveCompteResponse.newBuilder()
                .setCompte(convertToGrpcCompte(savedCompte))
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // Helper method to convert JPA entity to gRPC message
    private Compte convertToGrpcCompte(com.example.tp18.entities.Compte entity) {
        return Compte.newBuilder()
                .setId(entity.getId())
                .setSolde(entity.getSolde())
                .setDateCreation(entity.getDateCreation())
                .setType(entity.getType() == TypeCompte.COURANT
                        ? com.example.tp18.stubs.TypeCompte.COURANT
                        : com.example.tp18.stubs.TypeCompte.EPARGNE)
                .build();
    }
}
