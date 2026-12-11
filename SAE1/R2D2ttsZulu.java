public class R2D2ttsZulu {
    private static final double FMIN = 150.0;
    private static final double FMAX = 3000.0;
    private static final String ALPHABET = "AÀBCÇDEÉÈFGHIJKLMNOPQRSTUVWXYZaàâbcçdeéèêëfgh'" +
            "iîïjklmnoôöpqrstuùvwxyz0123456789.;?";
    private static final double FREQUENCY_STEP = (FMAX - FMIN) / ALPHABET.length();
    private static final String VOYELLES = "AÀEÉÈIOUYaàâeéèiîïoôuùy";
    private static final String PONCTUATION = ",;:.?!" ;

    private static final int DUREE_VOYELLE_MS = 100;
    private static final int DUREE_CONSONNE_CHIFFRE_MS = 50;
    private static final int PAUSE_ENTRE_LETTRES_MS = 5;
    private static final int DUREE_ESPACE_MS = 50;
    private static final int DUREE_PONCTUATION_MS = 150;
    private static final int DUREE_SILENCE_FINAL_MS = 200;



    public static void main(String[] args) {
        String fichierEntree = null;
        String fichierSortie = "r2d2.wav";
        boolean jouerAudio = true;

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("-f") && i + 1 < args.length) {
                fichierEntree = args[++i];
            } else if (args[i].equals("-o") && i + 1 < args.length) {
                fichierSortie = args[++i];
            } else if (args[i].equals("-noplay")) {
                jouerAudio = false;
            } else if (args[i].equals("-nosave")) {
                fichierSortie = null;
            }
        }

        String texte;
        if (fichierEntree != null) {
            In lecteur = new In(fichierEntree);
            texte = lecteur.readAll();
        } else {
            System.out.println("Entrez votre phrase puis appuyez sur Entrée :");
            texte = StdIn.readLine();
        }

        double[] son = sonDuTexte(texte);

        if (fichierSortie != null) {
            StdAudio.save(fichierSortie, son);
            System.out.println("Fichier audio enregistré : " + fichierSortie);
        }

        if (jouerAudio) {
            for (int i = 0; i < son.length; i++) {
                StdAudio.play(son[i]);
            }
        }
    }

    /**
     * Traduit la chaine fournie en entrée en
     * un tableau d'échantillons représentant le signal audio
     * @param texte le texte à lire
     * @return le tableau des échantillons du signal audio
     */
    private static double[] sonDuTexte(String texte) {
        if (texte == null || texte.equals("")) {
            return sinus(0, 0);
        }

        double[] echantillonPause = sinus(0, PAUSE_ENTRE_LETTRES_MS);
        double[] echantillonFin = sinus(0, DUREE_SILENCE_FINAL_MS);

        // Calcul exact de la taille du tableau en additionnant les échantillons réels de chaque morceau
        int nbEchantillons = 0;
        for (int i = 0; i < texte.length(); i++) {
            int dureeSymbole = dureeSymboleMs(texte.charAt(i));
            if (dureeSymbole > 0) {
                nbEchantillons += sinus(0, dureeSymbole).length;
                if (i < texte.length() - 1) {
                    nbEchantillons += echantillonPause.length;
                }
            }
        }
        nbEchantillons += echantillonFin.length;

        double[] son = new double[nbEchantillons];
        int pos = 0;

        for (int i = 0; i < texte.length(); i++) {
            char symbole = texte.charAt(i);
            if (dureeSymboleMs(symbole) == 0) {
                continue; // Ignore les caractères non gérés comme \n ou \r
            }

            double[] echantillonSymbole = sonDuSymbole(symbole);
            for (int k = 0; k < echantillonSymbole.length; k++) {
                son[pos + k] = echantillonSymbole[k];
            }
            pos += echantillonSymbole.length;

            if (i < texte.length() - 1) {
                for (int k = 0; k < echantillonPause.length; k++) {
                    son[pos + k] = echantillonPause[k];
                }
                pos += echantillonPause.length;
            }
        }

        for (int k = 0; k < echantillonFin.length; k++) {
            son[pos + k] = echantillonFin[k];
        }

        return son;
    }

    /**
     * Génère le signal audio associé à un symbole 'prononçable'
     * @param symbole
     * @return le tableau des échantillons du signal audio
     */
    private static double[] sonDuSymbole(char symbole) {
        return sinus(frequence(symbole),dureeSymboleMs(symbole));
    }

    /**
     * Calcule la durée audio du symbole en paramètre
     * @param symbole
     * @return durée en ms
     */
    private static int dureeSymboleMs(char symbole) {
        if (symbole == ' ')
            return DUREE_ESPACE_MS;
//      PONCTUATION
        else if (PONCTUATION.indexOf(symbole)!=-1)
            return DUREE_PONCTUATION_MS;
//        Voyelles
        else if (VOYELLES.indexOf(symbole)!=-1)
            return DUREE_VOYELLE_MS;
        else if (ALPHABET.indexOf(symbole)!=-1)
            return DUREE_CONSONNE_CHIFFRE_MS;
        else return 0;


    }

    /**
     * Calcule la durée audio du texte en paramètre
     * @param texte
     * @return durée en ms
     */
    private static int dureeDuTexteMs(String texte) {
        int duree = 0;
        int d;
        if (texte == null || texte.equals(""))
            return duree;
        for (int i =0; i<texte.length(); i++){
            d= dureeSymboleMs(texte.charAt(i));
            if (d > 0) {
                duree += d + PAUSE_ENTRE_LETTRES_MS;
            }
        }
        if (duree > 0) {
            duree -= PAUSE_ENTRE_LETTRES_MS;
        }
        duree += DUREE_SILENCE_FINAL_MS;
        return duree;

    }

    /**
     * Calcule la fréquence de la sinusoïde associée au symbole
     * en paramètre.
     * @param symbole
     * @return fréquence associée au symbole, 0 si pas prononçable.
     */
    private static double frequence(char symbole) {
        int i = ALPHABET.indexOf(symbole);
        if (i==-1 || PONCTUATION.indexOf(symbole) != -1){
            return 0;
        }
        else{
            return FMIN + i * FREQUENCY_STEP;
        }


    }

    /**
     * Génère un signal sinusoïdal pur
     * @param frequence
     * @param dureeMs
     * @return tableau des échantillons
     */


    private static double[] sinus(double frequence, int dureeMs) {
        int nbEchantillons = (int) (StdAudio.SAMPLE_RATE * (dureeMs / 1000.0));
        double[] echantillons = new double[nbEchantillons];
        if (frequence == 0.0)
            return echantillons;
        for (int i = 0; i < nbEchantillons; i++)
            echantillons[i] = Math.sin(2.0 * Math.PI * frequence * i / StdAudio.SAMPLE_RATE);
        return echantillons;
    }

    // Vous définirez ici les méthodes nécessaires pour l'animation de R2D2

    private static void draw_r2D2(){
        
    }

}
