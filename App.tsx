import React, { useEffect, useState } from 'react';
import {
  StyleSheet,
  View,
  Text,
  Alert,
  PermissionsAndroid,
  Platform,
  AppState,
} from 'react-native';
import MapView, {
  Marker,
  PROVIDER_GOOGLE,
  Callout,
} from 'react-native-maps';
import { NativeModules } from 'react-native';

const { LocationModule } = NativeModules;

if (!LocationModule) {
  throw new Error('LocationModule is not linked');
}

interface Place {
  id: string;
  name: string;
  latitude: number;
  longitude: number;
  distance: number;
}

interface UserLocation {
  latitude: number;
  longitude: number;
}

const INITIAL_DELTA = {
  latitudeDelta: 0.05,
  longitudeDelta: 0.05,
};

function App(): React.JSX.Element {
  const [userLocation, setUserLocation] = useState<UserLocation | null>(null);
  const [places, setPlaces] = useState<Place[]>([]);

  useEffect(() => {
    if (Platform.OS === 'android') {
      requestLocationPermission();
    } else {
      fetchLocationAndPlaces();
    }
  }, []);

  useEffect(() => {
    const subscription = AppState.addEventListener('change', state => {
      if (state === 'active' && !userLocation) {
        fetchLocationAndPlaces();
      }
    });
    return () => subscription.remove();
  }, [userLocation]);

  const requestLocationPermission = async () => {
    const granted = await PermissionsAndroid.request(
      PermissionsAndroid.PERMISSIONS.ACCESS_FINE_LOCATION,
    );

    if (granted === PermissionsAndroid.RESULTS.GRANTED) {
      fetchLocationAndPlaces();
    }
  };

  const fetchLocationAndPlaces = async () => {
    try {
      const location = await LocationModule.getCurrentLocation();
      setUserLocation({
        latitude: location.latitude,
        longitude: location.longitude,
      });
      const nearbyPlaces = await LocationModule.getNearbyPlaces(
        location.latitude,
        location.longitude,
      );
      setPlaces(nearbyPlaces);
    } catch (err: any) {
      if (err.message?.includes('Location services are disabled')) {
        Alert.alert(
          'Enable Location Accuracy',
          'Please turn on Location Accuracy to get your current location.',
          [
            {
              text: 'Open Settings',
              onPress: () => LocationModule.openLocationSettings(),
            },
            {
              text: 'Cancel',
              style: 'cancel'
            }
          ]);
      }
      else { Alert.alert('Error', err.message || 'Failed to fetch location'); }
    }
  };

  if (!userLocation) {
    return (
      <View style={styles.center}>
        <Text>Fetching location...</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <MapView
        provider={PROVIDER_GOOGLE}
        style={styles.map}
        initialRegion={{
          latitude: userLocation.latitude,
          longitude: userLocation.longitude,
          ...INITIAL_DELTA,
        }}
      >
        <Marker
          coordinate={userLocation}
          title="You are here"
        />
        {places.map(place => (
          <Marker
            key={place.id}
            coordinate={{
              latitude: place.latitude,
              longitude: place.longitude,
            }}
          >
            <Callout>
              <View style={styles.callout}>
                <Text style={styles.placeName}>{place.name}</Text>
                <Text style={styles.distance}>
                  {place.distance.toFixed(2)} km away
                </Text>
              </View>
            </Callout>
          </Marker>
        ))}
      </MapView>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1 },
  map: { flex: 1 },
  center: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  callout: {
    minWidth: 140,
  },
  placeName: {
    fontWeight: 'bold',
    fontSize: 14,
  },
  distance: {
    marginTop: 4,
    color: '#555',
  },
});

export default App;
