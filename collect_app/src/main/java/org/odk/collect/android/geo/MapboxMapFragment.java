package org.odk.collect.android.geo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.fragment.app.FragmentManager;

import org.odk.collect.maps.MapFragment;
import org.odk.collect.maps.MapPoint;

import java.util.List;

// Brand change ----
public class MapboxMapFragment extends org.odk.collect.android.geo.mapboxsdk.MapFragment
        implements MapFragment {

    // During Robolectric tests, Google Play Services is unavailable; sadly, the
    // "map" field will be null and many operations will need to be stubbed out.
    @VisibleForTesting public static boolean testMode;

    @Override
    public void addTo(FragmentManager fragmentManager, int containerId, @Nullable ReadyListener readyListener, @Nullable ErrorListener errorListener) {

    }

    @NonNull
    @Override
    public MapPoint getCenter() {
        return null;
    }

    @Override
    public double getZoom() {
        return 0;
    }

    @Override
    public void setCenter(@Nullable MapPoint center, boolean animate) {

    }

    @Override
    public void zoomToPoint(@Nullable MapPoint center, boolean animate) {

    }

    @Override
    public void zoomToPoint(@Nullable MapPoint center, double zoom, boolean animate) {

    }

    @Override
    public void zoomToBoundingBox(Iterable<MapPoint> points, double scaleFactor, boolean animate) {

    }

    @Override
    public int addMarker(MapPoint point, boolean draggable, String iconAnchor, int iconDrawableId) {
        return 0;
    }

    @Override
    public void setMarkerIcon(int featureId, int drawableId) {

    }

    @Override
    public MapPoint getMarkerPoint(int featureId) {
        return null;
    }

    @Override
    public int addDraggablePoly(@NonNull Iterable<MapPoint> points, boolean closedPolygon) {
        return 0;
    }

    @Override
    public void appendPointToPoly(int featureId, @NonNull MapPoint point) {

    }

    @Override
    public void removePolyLastPoint(int featureId) {

    }

    @NonNull
    @Override
    public List<MapPoint> getPolyPoints(int featureId) {
        return null;
    }

    @Override
    public void clearFeatures() {

    }

    @Override
    public void setClickListener(@Nullable PointListener listener) {

    }

    @Override
    public void setLongPressListener(@Nullable PointListener listener) {

    }

    @Override
    public void setFeatureClickListener(@Nullable FeatureListener listener) {

    }

    @Override
    public void setDragEndListener(@Nullable FeatureListener listener) {

    }

    @Override
    public void setGpsLocationEnabled(boolean enabled) {

    }

    @Nullable
    @Override
    public MapPoint getGpsLocation() {
        return null;
    }

    @Nullable
    @Override
    public String getLocationProvider() {
        return null;
    }

    @Override
    public void runOnGpsLocationReady(@NonNull ReadyListener listener) {

    }

    @Override
    public void setGpsLocationListener(@Nullable PointListener listener) {

    }

    @Override
    public void setRetainMockAccuracy(boolean retainMockAccuracy) {

    }
}
