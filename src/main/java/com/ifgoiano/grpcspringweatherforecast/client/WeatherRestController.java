package com.ifgoiano.grpcspringweatherforecast.client;

import com.ifgoiano.grpcspringweatherforecast.grpc.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class WeatherRestController {

    @GrpcClient("weatherService")
    private WeatherServiceGrpc.WeatherServiceBlockingStub weatherServiceStub;

    @PostMapping("/cidade")
    public String cadastrarCidade(@RequestBody Map<String, String> body) {
        String nome = body.get("nome");
        NovaCidadeRequest request = NovaCidadeRequest.newBuilder().setCidade(nome).build();
        NovaCidadeResponse response = weatherServiceStub.cadastrarCidade(request);
        return response.getMensagem();
    }

    @GetMapping("/cidades")
    public List<String> listarCidades() {
        Empty request = Empty.newBuilder().build();
        CidadesResponse response = weatherServiceStub.listarCidades(request);
        return response.getCidadesList();
    }

    @GetMapping("/temperatura")
    public String obterTemperaturaAtual(@RequestParam("cidade") String cidade) {
        TemperaturaRequest request = TemperaturaRequest.newBuilder().setCidade(cidade).build();
        TemperaturaResponse response = weatherServiceStub.obterTemperaturaAtual(request);
        return "A temperatura em " + cidade + " é: " + response.getTemperatura() + "°C";
    }

    @GetMapping("/previsao")
    public List<Float> previsaoCincoDias(@RequestParam("cidade") String cidade) {
        PrevisaoRequest request = PrevisaoRequest.newBuilder().setCidade(cidade).build();
        PrevisaoResponse response = weatherServiceStub.previsaoCincoDias(request);
        return response.getTemperaturasList();
    }

    @GetMapping("/estatisticas")
    public Map<String, Float> estatisticasClimaticas(@RequestParam("cidade") String cidade) {
        EstatisticasRequest request = EstatisticasRequest.newBuilder().setCidade(cidade).build();
        EstatisticasResponse response = weatherServiceStub.estatisticasClimaticas(request);
        return Map.of(
                "media", response.getMedia(),
                "minima", response.getMinima(),
                "maxima", response.getMaxima()
        );
    }
}
