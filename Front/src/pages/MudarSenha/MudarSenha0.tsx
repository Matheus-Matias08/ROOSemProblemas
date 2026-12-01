import React, { useState } from 'react';
import {
  StyleSheet,
  Text,
  View,
  TextInput,
  TouchableOpacity,
  ImageBackground,
  Image,
  SafeAreaView,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  ActivityIndicator,
} from 'react-native';
import { api } from '../../service/api';

export default function MudarSenha0({ navigation }: any) {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [erro, setErro] = useState('');

  const isFormValid = email.includes('@') && email.includes('.');

    const handleEnviar = async () => {
    if (!isFormValid || loading) return;
    setErro('');
    setLoading(true);
    try {
      await api.post('/usuarios/esqueci-senha', { email: email.trim() }, { timeout: 30000 });
    } catch (e: any) {
      console.log('Aviso ao pedir código:', e?.message);
    } finally {
      setLoading(false);
    }
    navigation.navigate('MudarSenha1', { email: email.trim() });
  };

  return (
    <ImageBackground
      source={require('../../../assets/images.jpg')}
      style={styles.backgroundImage}
      resizeMode="cover"
    >
      <SafeAreaView style={styles.container}>
        <KeyboardAvoidingView
          behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
          style={styles.keyboardView}
        >
          <ScrollView contentContainerStyle={styles.scrollContent}>
            <View style={styles.card}>
              <TouchableOpacity style={styles.backButton} onPress={() => navigation.goBack()}>
                <Text style={styles.backButtonText}>←</Text>
              </TouchableOpacity>

              <View style={styles.logoContainer}>
                <Image
                  source={require('../../../assets/logo.png')}
                  style={styles.logoImage}
                  resizeMode="contain"
                />
                <View style={styles.brandTextContainer}>
                  <Text style={styles.brandGreen}>ROOSEM</Text>
                  <Text style={styles.brandWhite}>PROBLEMAS</Text>
                </View>
              </View>

              <Text style={styles.titleText}>Digite o e-mail da sua conta</Text>

              <View style={styles.formContainer}>
                <TextInput
                  style={styles.input}
                  placeholder="E-mail"
                  placeholderTextColor="#8E8E93"
                  keyboardType="email-address"
                  autoCapitalize="none"
                  value={email}
                  onChangeText={setEmail}
                />

                {erro ? <Text style={styles.erroText}>{erro}</Text> : null}

                <TouchableOpacity
                  style={[styles.button, isFormValid && styles.buttonActive]}
                  disabled={!isFormValid || loading}
                  onPress={handleEnviar}
                >
                  {loading ? (
                    <ActivityIndicator color="#000000" />
                  ) : (
                    <Text style={[styles.buttonText, isFormValid && styles.buttonTextActive]}>
                      ENVIAR CÓDIGO
                    </Text>
                  )}
                </TouchableOpacity>
              </View>
            </View>
          </ScrollView>
        </KeyboardAvoidingView>
      </SafeAreaView>
    </ImageBackground>
  );
}

const styles = StyleSheet.create({
  backgroundImage: { flex: 1, width: '100%', height: '100%' },
  container: { flex: 1 },
  keyboardView: { flex: 1 },
  scrollContent: { flexGrow: 1, justifyContent: 'center', alignItems: 'center', padding: 20 },
  card: {
    width: '100%',
    maxWidth: 380,
    backgroundColor: 'rgba(23, 23, 23, 0.92)',
    borderRadius: 28,
    paddingHorizontal: 24,
    paddingVertical: 36,
    alignItems: 'center',
    elevation: 8,
  },
  backButton: { position: 'absolute', top: 20, left: 20, zIndex: 10 },
  backButtonText: { color: '#FFFFFF', fontSize: 24, fontWeight: 'bold' },
  logoContainer: { alignItems: 'flex-start', width: '100%', paddingLeft: 8, marginTop: 15, marginBottom: 20 },
  logoImage: { width: 60, height: 60, marginBottom: 6 },
  brandTextContainer: { alignItems: 'flex-start' },
  brandGreen: { color: '#00FF00', fontSize: 34, fontWeight: '900', letterSpacing: 0.5, lineHeight: 38 },
  brandWhite: { color: '#FFFFFF', fontSize: 34, fontWeight: '900', letterSpacing: 0.5, lineHeight: 38 },
  titleText: { color: '#FFFFFF', fontSize: 16, fontWeight: '700', alignSelf: 'flex-start', paddingLeft: 4, marginBottom: 16 },
  formContainer: { width: '100%', gap: 14 },
  input: { width: '100%', height: 52, borderWidth: 1, borderColor: '#48484A', borderRadius: 26, paddingHorizontal: 20, color: '#FFFFFF', fontSize: 15 },
  erroText: { color: '#FF453A', fontSize: 13, textAlign: 'center' },
  button: { width: '100%', height: 52, backgroundColor: '#4A4A4A', borderRadius: 26, justifyContent: 'center', alignItems: 'center', marginTop: 8 },
  buttonText: { color: '#E5E5EA', fontSize: 16, fontWeight: '700', letterSpacing: 0.8 },
  buttonActive: { backgroundColor: '#00FF00' },
  buttonTextActive: { color: '#000000' },
});