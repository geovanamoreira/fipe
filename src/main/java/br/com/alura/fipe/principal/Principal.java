package br.com.alura.fipe.principal;

import br.com.alura.fipe.model.DadosVeiculo;
import br.com.alura.fipe.model.Modelos;
import br.com.alura.fipe.model.Veiculo;
import br.com.alura.fipe.service.ConsumoAPI;
import br.com.alura.fipe.service.ConverteDados;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {
    private Scanner leitura = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConverteDados converteDados = new ConverteDados();

    private final String ENDERECO = "https://parallelum.com.br/fipe/api/v1/";

    public void exibeMenu(){
        var menu = """
                \nQual tipo de veículo você quer pesquisar?:
                Carros
                Motos
                Caminhões
                """;

        System.out.println(menu);
        var tipo = leitura.nextLine();
        String endereco;

        if (tipo.toLowerCase().contains("carr")){
            endereco = ENDERECO + "carros/marcas";
        } else if (tipo.toLowerCase().contains("mot")) {
            endereco = ENDERECO + "motos/marcas";
        }
        else {
            endereco = ENDERECO + "caminhoes/marcas";
        }

        var json = consumoAPI.obterDados(endereco);

        var marcas = converteDados.obterLista(json, DadosVeiculo.class);
        marcas.stream()
                .sorted(Comparator.comparing(DadosVeiculo::codigo))
                .forEach(System.out::println);

        System.out.println("\nInfome o código da marca para consulta: ");
        int codigoMarca = leitura.nextInt();
        leitura.nextLine();

        endereco = endereco + "/" + codigoMarca + "/modelos";
        json = consumoAPI.obterDados(endereco);
        var modeloLista = converteDados.obterDados(json, Modelos.class);
        System.out.println("Modelos dessa marca: ");
        modeloLista.modelos().stream()
                .sorted(Comparator.comparing(DadosVeiculo::codigo))
                .forEach(System.out::println);

        System.out.println("\nDigite um trecho do nome do carro a ser buscado: ");
        var nomeVeiculo = leitura.nextLine();

        List<DadosVeiculo> modelosFiltrados = modeloLista.modelos().stream()
                .filter(m -> m.nome().toLowerCase().contains(nomeVeiculo))
                .collect(Collectors.toList());

        System.out.println("\nModelos filtrados: ");
        modelosFiltrados.forEach(System.out::println);

        System.out.println("Digite o código do modelo do carro para buscar os valores de avaliação: ");
        var codigoModelo = leitura.nextLine();

        endereco = endereco + "/" + codigoModelo + "/anos";
        json = consumoAPI.obterDados(endereco);
        List<DadosVeiculo> anos = converteDados.obterLista(json, DadosVeiculo.class);
        List<Veiculo> veiculos = new ArrayList<>();

        for (int i = 0; i < anos.size(); i++){
            var enderecoAnos = endereco + "/" + anos.get(i).codigo();
            json = consumoAPI.obterDados(enderecoAnos);
            Veiculo veiculo = converteDados.obterDados(json, Veiculo.class);
            veiculos.add(veiculo);
        }
        System.out.println("Todos os veículos filtrados com avaliações por ano: ");
        veiculos.forEach(System.out::println);
    }
}
