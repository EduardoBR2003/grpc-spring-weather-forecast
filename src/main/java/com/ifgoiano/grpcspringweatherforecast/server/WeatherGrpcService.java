package com.ifgoiano.grpcspringweatherforecast.server;

import com.ifgoiano.grpcspringweatherforecast.grpc.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@GrpcService
public class WeatherGrpcService extends WeatherServiceGrpc.WeatherServiceImplBase {

    // Simulating database
    private final Map<String, Float> temperaturasAtuais = new ConcurrentHashMap<>();
    private final Map<String, List<Float>> previsoes = new ConcurrentHashMap<>();

    public WeatherGrpcService() {
        // Mock data
        temperaturasAtuais.put("Urutai", 28.5f);
        temperaturasAtuais.put("Pires do Rio", 29.0f);
        previsoes.put("Urutai", List.of(28.5f, 29.0f, 30.2f, 27.8f, 26.5f));
        previsoes.put("Pires do Rio", List.of(29.0f, 30.1f, 31.0f, 28.5f, 27.0f));
    }

    @Override
    public void obterTemperaturaAtual(TemperaturaRequest request, StreamObserver<TemperaturaResponse> responseObserver) {
        String cidade = request.getCidade();
        Float temp = temperaturasAtuais.getOrDefault(cidade, -999.0f); // Default for not found
        TemperaturaResponse response = TemperaturaResponse.newBuilder().setTemperatura(temp).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void previsaoCincoDias(PrevisaoRequest request, StreamObserver<PrevisaoResponse> responseObserver) {
        String cidade = request.getCidade();
        List<Float> temps = previsoes.getOrDefault(cidade, new ArrayList<>());
        PrevisaoResponse response = PrevisaoResponse.newBuilder().addAllTemperaturas(temps).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void listarCidades(Empty request, StreamObserver<CidadesResponse> responseObserver) {
        CidadesResponse response = CidadesResponse.newBuilder()
                .addAllCidades(temperaturasAtuais.keySet())
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void cadastrarCidade(NovaCidadeRequest request, StreamObserver<NovaCidadeResponse> responseObserver) {
        String cidade = request.getCidade();
        if (!temperaturasAtuais.containsKey(cidade)) {
            float tempSimulada = 20.0f + (float) (Math.random() * 15.0f);
            temperaturasAtuais.put(cidade, tempSimulada);
            
            List<Float> novaPrevisao = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                novaPrevisao.add(tempSimulada + (float) (Math.random() * 5.0f - 2.5f));
            }
            previsoes.put(cidade, novaPrevisao);

            NovaCidadeResponse response = NovaCidadeResponse.newBuilder()
                    .setMensagem("Cidade " + cidade + " cadastrada com sucesso com temperatura simulada de " + tempSimulada)
                    .build();
            responseObserver.onNext(response);
        } else {
            NovaCidadeResponse response = NovaCidadeResponse.newBuilder()
                    .setMensagem("Cidade " + cidade + " já existe.")
                    .build();
            responseObserver.onNext(response);
        }
        responseObserver.onCompleted();
    }

    @Override
    public void estatisticasClimaticas(EstatisticasRequest request, StreamObserver<EstatisticasResponse> responseObserver) {
        String cidade = request.getCidade();
        List<Float> temps = previsoes.get(cidade);
        if (temps == null || temps.isEmpty()) {
            EstatisticasResponse response = EstatisticasResponse.newBuilder()
                    .setMedia(0).setMinima(0).setMaxima(0).build();
            responseObserver.onNext(response);
        } else {
            float min = temps.get(0);
            float max = temps.get(0);
            float sum = 0;
            for (Float t : temps) {
                if (t < min) min = t;
                if (t > max) max = t;
                sum += t;
            }
            float avg = sum / temps.size();

            EstatisticasResponse response = EstatisticasResponse.newBuilder()
                    .setMedia(avg).setMinima(min).setMaxima(max).build();
            responseObserver.onNext(response);
        }
        responseObserver.onCompleted();
    }
}
