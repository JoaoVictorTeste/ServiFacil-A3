import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Busca de endereço pelo CEP na API pública ViaCEP (precisa de internet). */
public class ViaCep {

    public static class Resultado {
        public boolean ok;
        public String erro = "", cep = "", rua = "", bairro = "", cidade = "", uf = "";
    }

    public static Resultado buscar(String cepBruto) {
        Resultado r = new Resultado();
        String cep = cepBruto == null ? "" : cepBruto.replaceAll("[^0-9]", "");
        if (cep.length() != 8) { r.erro = "O CEP deve ter 8 dígitos."; return r; }
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) new URL("https://viacep.com.br/ws/" + cep + "/json/").openConnection();
            con.setConnectTimeout(4000);
            con.setReadTimeout(4000);
            con.setRequestProperty("Accept", "application/json");
            int codigo = con.getResponseCode();
            if (codigo != 200) { r.erro = "Serviço de CEP indisponível (" + codigo + ")."; return r; }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"))) {
                String linha;
                while ((linha = br.readLine()) != null) sb.append(linha).append('\n');
            }
            String json = sb.toString();
            if (json.contains("\"erro\"")) { r.erro = "CEP não encontrado."; return r; }
            r.cep = cep;
            r.rua = campo(json, "logradouro");
            r.bairro = campo(json, "bairro");
            r.cidade = campo(json, "localidade");
            r.uf = campo(json, "uf");
            r.ok = true;
        } catch (IOException e) {
            r.erro = "Sem conexão com o serviço de CEP. Preencha manualmente.";
        } finally {
            if (con != null) con.disconnect();
        }
        return r;
    }

    private static String campo(String json, String nome) {
        Matcher m = Pattern.compile("\"" + nome + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? desescapar(m.group(1)) : "";
    }

    private static String desescapar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' && i + 1 < s.length()) {
                char n = s.charAt(i + 1);
                if (n == 'u' && i + 5 < s.length()) {
                    try { sb.append((char) Integer.parseInt(s.substring(i + 2, i + 6), 16)); i += 5; continue; }
                    catch (NumberFormatException ignored) { }
                } else if (n == '"' || n == '\\' || n == '/') { sb.append(n); i++; continue; }
            }
            sb.append(ch);
        }
        return sb.toString();
    }
}