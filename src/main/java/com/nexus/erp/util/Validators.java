package com.nexus.erp.util;

public class Validators {

    public static String formataCpfCnpj(String cpfCnpj){
        if(cpfCnpj == null || cpfCnpj.isEmpty()) {return null;}

        if(cpfCnpj.length()==11){
            return formataCPF(cpfCnpj);
        } else if (cpfCnpj.length()==14) {
            return formataCNPJ(cpfCnpj);
        }
        return null;
    }

    public static String formataCPF(String cpf) {
        cpf = cpf.replaceAll("\\D", "");
        if (cpf.length() >= 10 && cpf.length() <= 11) {
            cpf = cpf.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d+)", "$1.$2.$3-$4");
        } else if (cpf.length() >= 6) {
            cpf = cpf.replaceFirst("(\\d{3})(\\d{3})(\\d+)", "$1.$2.$3");
        } else if (cpf.length() >= 3) {
            cpf = cpf.replaceFirst("(\\d{3})(\\d+)", "$1.$2");
        }
        return cpf;
    }

    public static String formataCNPJ(String cnpj) {
        cnpj = cnpj.replaceAll("\\D", "");
        if (cnpj.length() >= 13 && cnpj.length() <= 14) {
            cnpj = cnpj.replaceFirst("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d+)", "$1.$2.$3/$4-$5");
        } else if (cnpj.length() >= 9) {
            cnpj = cnpj.replaceFirst("(\\d{2})(\\d{3})(\\d{3})(\\d+)", "$1.$2.$3/$4");
        } else if (cnpj.length() >= 6) {
            cnpj = cnpj.replaceFirst("(\\d{2})(\\d{3})(\\d+)", "$1.$2.$3");
        } else if (cnpj.length() >= 3) {
            cnpj = cnpj.replaceFirst("(\\d{2})(\\d+)", "$1.$2");
        }
        return cnpj;
    }

    public static String formataCelular(String celular) {
        if(celular == null){
            return "";
        }
        celular = celular.replaceAll("\\D", "");

        if (celular.length() >= 7 && celular.length() <= 11) {
            celular = celular.replaceFirst("(\\d{2})(\\d{5})(\\d+)", "($1) $2-$3");
        } else if (celular.length() >= 3) {
            celular = celular.replaceFirst("(\\d{2})(\\d+)", "($1) $2");
        }
        return celular;
    }

    public static String formataCEP(String cep) {
        cep = cep.replaceAll("\\D", "");
        if (cep.length() == 8) {
            cep = cep.replaceFirst("(\\d{5})(\\d{3})", "$1-$2");
        } else if (cep.length() >= 5) {
            cep = cep.replaceFirst("(\\d{5})", "$1-");
        }
        return cep;
    }


    public static boolean isCNPJValid(String cnpj) {
        cnpj = cnpj.replaceAll("\\D", "");

        if (cnpj.length() != 14) {
            return false;
        }

        if (cnpj.chars().distinct().count() == 1) {
            return false;
        }

        try {
            int[] peso1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
            int[] peso2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

            int soma = 0;
            for (int i = 0; i < 12; i++) {
                soma += Character.getNumericValue(cnpj.charAt(i)) * peso1[i];
            }
            int resto = soma % 11;
            int digito1 = (resto < 2) ? 0 : 11 - resto;

            soma = 0;
            for (int i = 0; i < 13; i++) {
                soma += Character.getNumericValue(cnpj.charAt(i)) * peso2[i];
            }
            resto = soma % 11;
            int digito2 = (resto < 2) ? 0 : 11 - resto;

            return digito1 == Character.getNumericValue(cnpj.charAt(12)) &&
                    digito2 == Character.getNumericValue(cnpj.charAt(13));
        } catch (NumberFormatException e) {
            return false;
        }
    }
    public static boolean isCPFValid(String cpf) {
        cpf = cpf.replaceAll("\\D", ""); // Remove tudo que não for número

        if (cpf.length() != 11) {
            return false;
        }

        if (cpf.chars().distinct().count() == 1) {
            return false;
        }

        try {
            int[] peso1 = {10, 9, 8, 7, 6, 5, 4, 3, 2};
            int[] peso2 = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};

            int soma = 0;
            for (int i = 0; i < 9; i++) {
                soma += Character.getNumericValue(cpf.charAt(i)) * peso1[i];
            }
            int resto = soma % 11;
            int digito1 = (resto < 2) ? 0 : 11 - resto;

            soma = 0;
            for (int i = 0; i < 10; i++) {
                soma += Character.getNumericValue(cpf.charAt(i)) * peso2[i];
            }
            resto = soma % 11;
            int digito2 = (resto < 2) ? 0 : 11 - resto;

            return digito1 == Character.getNumericValue(cpf.charAt(9)) &&
                    digito2 == Character.getNumericValue(cpf.charAt(10));
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
