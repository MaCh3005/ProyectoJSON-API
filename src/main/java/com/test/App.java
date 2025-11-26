package com.test;

import com.google.gson.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class App extends JFrame {

    private JTextField txtPokemon;
    private JButton btnConsultar;
    private JPanel panelPokemons;
    private JScrollPane scrollPane;

    private JsonArray resultados;

    public App() {
        setTitle("Proyecto API JSON");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        resultados = new JsonArray();

        JPanel panelArriba = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelArriba.setBackground(new Color(220, 20, 60)); 
        txtPokemon = new JTextField(20);
        txtPokemon.setFont(new Font("Arial", Font.PLAIN, 16));
        btnConsultar = new JButton("Agregar Pokémon");
        btnConsultar.setBackground(new Color(255, 215, 0)); 
        btnConsultar.setForeground(Color.BLACK);
        btnConsultar.setFocusPainted(false);

        panelArriba.add(new JLabel("Nombre del Pokémon:"));
        panelArriba.add(txtPokemon);
        panelArriba.add(btnConsultar);
        add(panelArriba, BorderLayout.NORTH);

        
        panelPokemons = new JPanel();
        panelPokemons.setLayout(new BoxLayout(panelPokemons, BoxLayout.Y_AXIS));
        panelPokemons.setBackground(new Color(245, 245, 245));
        scrollPane = new JScrollPane(panelPokemons);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        btnConsultar.addActionListener(e -> {
            String nombre = txtPokemon.getText().trim();
            if (!nombre.isEmpty()) {
                JsonObject datos = simplificarDatos(consumirAPI(nombre));
                if (datos != null) {
                    resultados.add(datos);
                    agregarTarjeta(datos);
                    guardarJSON();
                    txtPokemon.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Error al consultar el Pokémon", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cargarPokemonsIniciales("src/main/java/com/data.json");
    }

    private void cargarPokemonsIniciales(String ruta) {
        String contenido = leerArchivoJSON(ruta);
        if (contenido == null) return;

        JsonObject json = JsonParser.parseString(contenido).getAsJsonObject();
        JsonArray pokemons = json.getAsJsonArray("pokemons");

        for (JsonElement p : pokemons) {
            String nombre = p.getAsString();
            JsonObject datos = simplificarDatos(consumirAPI(nombre));
            if (datos != null) {
                resultados.add(datos);
                agregarTarjeta(datos);
            }
        }

        guardarJSON();
    }

    private void agregarTarjeta(JsonObject pokemon) {
        JPanel tarjeta = new JPanel();
        tarjeta.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        tarjeta.setLayout(new GridBagLayout());
        tarjeta.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tarjeta.setOpaque(true);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 10, 5, 10);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblNombre = new JLabel("Nombre: " + pokemon.get("name").getAsString());
        lblNombre.setFont(new Font("Verdana", Font.BOLD, 18));
        lblNombre.setForeground(new Color(30, 144, 255));

        JLabel lblID = new JLabel("ID: " + pokemon.get("id").getAsInt());
        lblID.setFont(new Font("Verdana", Font.PLAIN, 14));
        lblID.setForeground(Color.DARK_GRAY);

        JLabel lblTipos = new JLabel("Tipos: " + pokemon.getAsJsonArray("types").toString());
        lblTipos.setFont(new Font("Verdana", Font.PLAIN, 14));
        lblTipos.setForeground(Color.MAGENTA);

        JLabel lblHabilidades = new JLabel("Habilidades: " + pokemon.getAsJsonArray("abilities").toString());
        lblHabilidades.setFont(new Font("Verdana", Font.PLAIN, 14));
        lblHabilidades.setForeground(Color.ORANGE.darker());

        c.gridy = 0; c.gridx = 0; tarjeta.add(lblNombre, c);
        c.gridy = 1; tarjeta.add(lblID, c);
        c.gridy = 2; tarjeta.add(lblTipos, c);
        c.gridy = 3; tarjeta.add(lblHabilidades, c);

        panelPokemons.add(Box.createVerticalStrut(10)); 
        panelPokemons.add(tarjeta);
        panelPokemons.revalidate();
    }

    
    public static String leerArchivoJSON(String ruta) {
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            StringBuilder json = new StringBuilder();
            String linea;
            while ((linea = br.readLine()) != null) json.append(linea);
            return json.toString();
        } catch (Exception e) {
            return null;
        }
    }

    public static JsonObject consumirAPI(String pokemon) {
        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + pokemon.toLowerCase());
            HttpURLConnection conexion = (HttpURLConnection) url.openConnection();
            conexion.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conexion.getInputStream()));
            StringBuilder respuesta = new StringBuilder();
            String linea;
            while ((linea = br.readLine()) != null) respuesta.append(linea);
            br.close();
            return JsonParser.parseString(respuesta.toString()).getAsJsonObject();
        } catch (Exception e) {
            System.out.println("Error al consultar API para " + pokemon + ": " + e.getMessage());
            return null;
        }
    }

    public static JsonObject simplificarDatos(JsonObject pokemonJson) {
        if (pokemonJson == null) return null;
        JsonObject simplificado = new JsonObject();
        simplificado.addProperty("name", pokemonJson.get("name").getAsString());
        simplificado.addProperty("id", pokemonJson.get("id").getAsInt());

        JsonArray tipos = new JsonArray();
        for (JsonElement tipoElem : pokemonJson.getAsJsonArray("types")) {
            tipos.add(tipoElem.getAsJsonObject().getAsJsonObject("type").get("name").getAsString());
        }
        simplificado.add("types", tipos);

        JsonArray habilidades = new JsonArray();
        for (JsonElement habElem : pokemonJson.getAsJsonArray("abilities")) {
            habilidades.add(habElem.getAsJsonObject().getAsJsonObject("ability").get("name").getAsString());
        }
        simplificado.add("abilities", habilidades);

        return simplificado;
    }

    private void guardarJSON() {
        try (FileWriter file = new FileWriter("datospokemones.json")) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(resultados, file);
        } catch (IOException e) {
            System.out.println("Error al guardar JSON: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}

