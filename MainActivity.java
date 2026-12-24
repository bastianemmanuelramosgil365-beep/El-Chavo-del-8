package com.bastianramos.chavo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

public class MainActivity extends Activity {

    private int episodioActual = 0;
    private boolean reproduciendo = false;
    private Handler temporizador;
    private Runnable tareaProgreso;
    private VideoView videoView;
    private AlertDialog dialogoReproductor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView channelList = findViewById(R.id.channelList);
        Button btnCerrar = findViewById(R.id.btnCerrar);

        String[] nombres = new String[EpisodeData.EPISODES.length];
        for (int i = 0; i < EpisodeData.EPISODES.length; i++) {
            nombres[i] = EpisodeData.EPISODES[i].name;
        }

        ArrayAdapter<String> adaptador = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                nombres
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = view.findViewById(android.R.id.text1);
                textView.setTextColor(Color.WHITE);
                return view;
            }
        };

        channelList.setAdapter(adaptador);
        channelList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                abrirReproductor(position);
            }
        });

        btnCerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private int dpAPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private void abrirReproductor(int indiceInicial) {
        detenerTemporizador();
        if (dialogoReproductor != null && dialogoReproductor.isShowing()) {
            dialogoReproductor.dismiss();
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        View vistaReproductor = inflater.inflate(R.layout.dialog_player, null);

        LinearLayout playerLayout = vistaReproductor.findViewById(R.id.playerLayout);
        final TextView currentTimeText = vistaReproductor.findViewById(R.id.currentTimeText);
        final TextView durationText = vistaReproductor.findViewById(R.id.durationText);
        final SeekBar seekBar = vistaReproductor.findViewById(R.id.seekBar);
        Button btnAnterior = vistaReproductor.findViewById(R.id.prevButton);
        final Button btnPlay = vistaReproductor.findViewById(R.id.playPauseButton);
        Button btnSiguiente = vistaReproductor.findViewById(R.id.nextButton);
        Button btnCerrarReproductor = vistaReproductor.findViewById(R.id.closePlayerButton);

        videoView = new VideoView(this);
        LinearLayout.LayoutParams parametrosVideo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpAPx(400)
        );
        videoView.setLayoutParams(parametrosVideo);
        videoView.setContentDescription("Área de visualización de video");
        playerLayout.addView(videoView, 0);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(vistaReproductor);
        builder.setTitle("");
        dialogoReproductor = builder.create();
        dialogoReproductor.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                detenerTemporizador();
                if (videoView != null) {
                    videoView.stopPlayback();
                }
            }
        });

        final Runnable[] reproducirRef = new Runnable[1];
        final int[] destinoIndice = new int[1];
        destinoIndice[0] = indiceInicial;

        reproducirRef[0] = new Runnable() {
            @Override
            public void run() {
                int indice = destinoIndice[0];
                episodioActual = indice;
                Episode ep = EpisodeData.EPISODES[indice];
                Toast.makeText(MainActivity.this, "Reproduciendo: " + ep.name, Toast.LENGTH_SHORT).show();

                if (videoView != null) {
                    videoView.stopPlayback();
                }

                if (ep.url == null || ep.url.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Episodio no disponible: " + ep.name, Toast.LENGTH_SHORT).show();
                    return;
                }

                seekBar.setProgress(0);
                currentTimeText.setText("00:00");
                durationText.setText("00:00");
                currentTimeText.setContentDescription("Tiempo actual de reproducción 0 segundos");
                durationText.setContentDescription("Duración total del video 0 segundos");

                videoView.setVideoURI(Uri.parse(ep.url));
                videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                    @Override
                    public void onPrepared(MediaPlayer mp) {
                        videoView.start();
                        reproduciendo = true;
                        btnPlay.setText("⏸");
                        btnPlay.setContentDescription("Pausar");
                    }
                });
                videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                    @Override
                    public boolean onError(MediaPlayer mp, int what, int extra) {
                        Toast.makeText(MainActivity.this, "Error al reproducir el video", Toast.LENGTH_SHORT).show();
                        return true;
                    }
                });
            }
        };

        btnAnterior.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int prev = episodioActual - 1;
                if (prev < 0) {
                    prev = EpisodeData.EPISODES.length - 1;
                }
                reproduciendo = false;
                destinoIndice[0] = prev;
                reproducirRef[0].run();
            }
        });

        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (videoView == null) {
                    return;
                }
                if (reproduciendo) {
                    videoView.pause();
                    btnPlay.setText("▶");
                    btnPlay.setContentDescription("Reproducir");
                    reproduciendo = false;
                } else {
                    videoView.start();
                    btnPlay.setText("⏸");
                    btnPlay.setContentDescription("Pausar");
                    reproduciendo = true;
                }
            }
        });

        btnSiguiente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int next = episodioActual + 1;
                if (next >= EpisodeData.EPISODES.length) {
                    next = 0;
                }
                reproduciendo = false;
                destinoIndice[0] = next;
                reproducirRef[0].run();
            }
        });

        btnCerrarReproductor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                detenerTemporizador();
                if (videoView != null) {
                    videoView.stopPlayback();
                }
                if (dialogoReproductor != null) {
                    dialogoReproductor.dismiss();
                }
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progreso, boolean delUsuario) {
                if (!delUsuario || videoView == null) {
                    return;
                }
                int duracion = videoView.getDuration();
                if (duracion > 0) {
                    int destino = (int) ((long) progreso * duracion / 100L);
                    videoView.seekTo(destino);
                    currentTimeText.setText(TimeUtils.formatoReloj(destino));
                    currentTimeText.setContentDescription(
                            "Tiempo actual de reproducción " + TimeUtils.tiempoHablado(destino)
                    );
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });

        temporizador = new Handler(Looper.getMainLooper());
        tareaProgreso = new Runnable() {
            @Override
            public void run() {
                if (videoView != null && dialogoReproductor != null && dialogoReproductor.isShowing()) {
                    int duracion = videoView.getDuration();
                    int posicion = videoView.getCurrentPosition();
                    if (duracion > 0) {
                        int porcentaje = (int) ((long) posicion * 100L / duracion);
                        seekBar.setProgress(porcentaje);
                        currentTimeText.setText(TimeUtils.formatoReloj(posicion));
                        durationText.setText(TimeUtils.formatoReloj(duracion));
                        currentTimeText.setContentDescription(
                                "Tiempo actual de reproducción " + TimeUtils.tiempoHablado(posicion)
                        );
                        durationText.setContentDescription(
                                "Duración total del video " + TimeUtils.tiempoHablado(duracion)
                        );
                    }
                    if (temporizador != null) {
                        temporizador.postDelayed(this, 1000L);
                    }
                }
            }
        };

        dialogoReproductor.show();
        temporizador.postDelayed(tareaProgreso, 1000L);
        reproducirRef[0].run();
    }

    private void detenerTemporizador() {
        if (temporizador != null) {
            temporizador.removeCallbacksAndMessages(null);
            temporizador = null;
        }
        tareaProgreso = null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        detenerTemporizador();
        if (videoView != null) {
            videoView.stopPlayback();
        }
        if (dialogoReproductor != null && dialogoReproductor.isShowing()) {
            dialogoReproductor.dismiss();
        }
    }
}
