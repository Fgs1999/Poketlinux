package com.poketlinux.probe.shizuku;

interface IProbeService {
    int getUid();
    int getGid();
    int[] getGroups();
    String getSelinuxContext();
    String getProcessContext();
    String statPath(String path);
}
