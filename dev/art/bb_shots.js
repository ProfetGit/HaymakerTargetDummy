// Orthographic captures of the scarecrow tab (run with --tab) into out/shots/: front, side, back, two 3/4 views.
// Camera angle in degrees around y from the front (-z), plus elevation. Grid and gizmos hidden.
(function () {
    const fs = require('fs');
    const dir = '/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/dev/art/out/shots/';
    fs.mkdirSync(dir, {recursive: true});
    const pv = Preview.selected;
    const hid = [];
    (Canvas.gizmos || []).concat((Canvas.scene.children || []).filter(c => c.name === 'grid_group' || c.isGridHelper))
        .forEach(g => { if (g.visible) { g.visible = false; hid.push(g); } });
    pv.loadAnglePreset(DefaultCameraPresets.find(p => p.id === 'north'));
    const views = [['front', 0, 0], ['side', 90, 0], ['back', 180, 0], ['three_quarter', 35, 18], ['three_quarter_back', 145, 18]];
    const R = 400, CY = 15;
    for (const [name, yaw, el] of views) {
        const a = yaw * Math.PI / 180, e = el * Math.PI / 180;
        pv.controls.target.set(0, CY, 0);
        pv.camOrtho.position.set(-Math.sin(a) * Math.cos(e) * R, CY + Math.sin(e) * R, -Math.cos(a) * Math.cos(e) * R);
        pv.camOrtho.up.set(0, 1, 0);
        pv.camOrtho.lookAt(0, CY, 0);
        pv.camOrtho.zoom = 0.6;
        pv.camOrtho.updateProjectionMatrix();
        pv.renderer.render(Canvas.scene, pv.camOrtho);
        fs.writeFileSync(dir + name + '.png', Buffer.from(pv.canvas.toDataURL('image/png').split(',')[1], 'base64'));
    }
    hid.forEach(g => { g.visible = true; });
    return views.length;
})();
