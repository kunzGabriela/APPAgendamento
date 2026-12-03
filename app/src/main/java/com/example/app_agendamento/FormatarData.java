package com.example.app_agendamento;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class FormatarData {
    public static String salvarData(String data) {
        try {
            SimpleDateFormat formatoTela = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat formatoBanco = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            return formatoBanco.format(formatoTela.parse(data));
        } catch (Exception e) {
            return "";
        }
    }

    public static String mostrarData(String data) {
        try {
            SimpleDateFormat formatoBanco = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            formatoBanco.setLenient(false);
            SimpleDateFormat formatoTela = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            return formatoTela.format(formatoBanco.parse(data));

        } catch (Exception e) {
            return data;
        }
    }
}

